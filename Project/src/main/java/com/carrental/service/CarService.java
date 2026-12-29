package com.carrental.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.carrental.exception.BranchNotFoundException;
import com.carrental.exception.CarNotAvailableException;
import com.carrental.exception.CarNotFoundException;
import com.carrental.model.Branch;
import com.carrental.model.Car;
import com.carrental.repository.BranchRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.MaintenanceRepository;
import com.carrental.repository.RentalRepository;

@Service
public class CarService {

    private static final Logger log = LoggerFactory.getLogger(CarService.class);

    private final CarRepository carRepository;
    private final RentalRepository rentalRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final BranchRepository branchRepository;

    public CarService(CarRepository carRepository,
                      RentalRepository rentalRepository,
                      MaintenanceRepository maintenanceRepository,
                      BranchRepository branchRepository) {
        this.carRepository = carRepository;
        this.rentalRepository = rentalRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.branchRepository = branchRepository;
    }

    private Branch resolveBranch(Branch branch) {
        if (branch == null) {
            return null;
        }
        int branchId = branch.getId();
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new BranchNotFoundException("Branch not found with id: " + branchId));
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }

    private boolean isCarAvailableForDates(Car car, LocalDate startDate, LocalDate endDate) {
        if (!car.isAvailable()) {
            return false;
        }
        boolean rentalConflict = rentalRepository.checkOverlap(car.getId(), startDate, endDate);
        boolean maintenanceConflict = maintenanceRepository.checkMaintenanceOverlap(car.getId(), startDate, endDate);
        return !rentalConflict && !maintenanceConflict;
    }

    private void ensureBranchExists(int branchId) {
        if (!branchRepository.existsById(branchId)) {
            throw new BranchNotFoundException("Branch not found with id: " + branchId);
        }
    }

    public Car addCar(Car car) {
        car.setBranch(resolveBranch(car.getBranch()));
        Car saved = carRepository.save(car);
        log.info("Car created: carId={} branchId={}",
                saved.getId(), saved.getBranch() != null ? saved.getBranch().getId() : null);
        return saved;
    }

    public Car updateCar(int id, Car updatedCar) {
        Car existingCar = getCar(id);
        existingCar.setBrand(updatedCar.getBrand());
        existingCar.setModel(updatedCar.getModel());
        existingCar.setPricePerDay(updatedCar.getPricePerDay());
        existingCar.setAvailable(updatedCar.isAvailable());
        if (updatedCar.getBranch() != null) {
            existingCar.setBranch(resolveBranch(updatedCar.getBranch()));
        }
        Car saved = carRepository.save(existingCar);
        log.info("Car updated: carId={} branchId={}",
                saved.getId(), saved.getBranch() != null ? saved.getBranch().getId() : null);
        return saved;
    }

    public Car assignCarToBranch(int carId, int branchId) {
        Car car = getCar(carId);
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new BranchNotFoundException("Branch not found with id: " + branchId));
        car.setBranch(branch);
        Car saved = carRepository.save(car);
        log.info("Car assigned to branch: carId={} branchId={}", saved.getId(), branchId);
        return saved;
    }

    public Car getCar(int id) {
        return carRepository.findById(id)
                .orElseThrow(() -> new CarNotFoundException("Car not found with ID: " + id));
    }

    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    public Page<Car> getAllCars(Pageable pageable) {
        return carRepository.findAll(pageable);
    }

    public void removeCar(int id) {
        if (!carRepository.existsById(id)) {
            throw new CarNotFoundException("Car not found with ID: " + id);
        }
        carRepository.deleteById(id);
    }

    public void rentCar(int carId) {
        Car car = getCar(carId);
        if (!car.isAvailable()) {
            throw new CarNotAvailableException("Car with id " + carId + " is not available");
        }
        car.setAvailable(false);
        carRepository.save(car);
    }

    public void returnCar(int carId) {
        Car car = getCar(carId);
        car.setAvailable(true);
        carRepository.save(car);
    }

    public List<Car> getAvailableCars(LocalDate startDate, LocalDate endDate) {
        return getAvailableCars(startDate, endDate, null);
    }

    public List<Car> getAvailableCars(LocalDate startDate, LocalDate endDate, Integer branchId) {
        if (branchId != null) {
            return getAvailableCarsByBranchAndDates(branchId, startDate, endDate);
        }
        validateDateRange(startDate, endDate);
        List<Car> availableCars = new ArrayList<>();
        for (Car car : carRepository.findAll()) {
            if (isCarAvailableForDates(car, startDate, endDate)) {
                availableCars.add(car);
            }
        }
        return availableCars;
    }

    public List<Car> getCarsByBranch(int branchId) {
        ensureBranchExists(branchId);
        return carRepository.findByBranchId(branchId);
    }

    public List<Car> getAvailableCarsByBranch(int branchId) {
        ensureBranchExists(branchId);
        return carRepository.findByBranchIdAndAvailableTrue(branchId);
    }

    public List<Car> getAvailableCarsByBranchAndDates(int branchId, LocalDate startDate, LocalDate endDate) {
        validateDateRange(startDate, endDate);
        ensureBranchExists(branchId);
        List<Car> availableCars = new ArrayList<>();
        for (Car car : carRepository.findByBranchId(branchId)) {
            if (isCarAvailableForDates(car, startDate, endDate)) {
                availableCars.add(car);
            }
        }
        return availableCars;
    }

    public void deleteCar(int carId) {
        carRepository.findById(carId)
                .orElseThrow(() -> new CarNotFoundException("The requested car not found"));
        if (rentalRepository.existsByCarId(carId)) {
            log.warn("Car deletion rejected: carId={} is linked to rentals", carId);
            throw new IllegalArgumentException("Car is associated with rental,so cannot be deleted");
        }
        carRepository.deleteById(carId);
        log.info("Car deleted: carId={}", carId);
    }
}
