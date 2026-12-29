package com.carrental.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.carrental.dto.MaintenanceRequest;
import com.carrental.exception.CarNotAvailableException;
import com.carrental.exception.CarNotFoundException;
import com.carrental.exception.MaintenanceNotFoundException;
import com.carrental.model.Car;
import com.carrental.model.Maintenance;
import com.carrental.repository.CarRepository;
import com.carrental.repository.MaintenanceRepository;
import com.carrental.repository.RentalRepository;

@Service
public class MaintenanceService {

    private static final Logger log = LoggerFactory.getLogger(MaintenanceService.class);

    private final CarRepository carRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final RentalRepository rentalRepository;

    public MaintenanceService(CarRepository carRepository,
                              MaintenanceRepository maintenanceRepository,
                              RentalRepository rentalRepository) {
        this.carRepository = carRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.rentalRepository = rentalRepository;
    }

    @Transactional
    public Maintenance scheduleMaintenance(MaintenanceRequest request) {
        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Maintenance start date cannot be in the past");
        }

        Car car = carRepository.findByIdForUpdate(request.getCarId())
                .orElseThrow(() -> new CarNotFoundException("Car not found"));

        if (maintenanceRepository.checkMaintenanceOverlap(request.getCarId(), startDate, endDate)) {
            throw new CarNotAvailableException("Car not available at selected dates due to maintenance");
        }

        boolean overlap = rentalRepository.checkOverlap(car.getId(), startDate, endDate);
        log.debug("Scheduling maintenance for carId={} from {} to {}, rentalOverlap={}",
                car.getId(), startDate, endDate, overlap);

        if (overlap) {
            throw new CarNotAvailableException("Car not available due to an active rental");
        }

        Maintenance maintenance = new Maintenance();
        maintenance.setCar(car);
        maintenance.setStartDate(startDate);
        maintenance.setEndDate(endDate);
        maintenance.setDescription(request.getDescription());
        Maintenance saved = maintenanceRepository.save(maintenance);
        log.info("Maintenance scheduled: maintenanceId={} carId={} startDate={} endDate={}",
                saved.getId(), car.getId(), startDate, endDate);
        return saved;
    }

    public List<Maintenance> getAllMaintenance() {
        return maintenanceRepository.findAll();
    }

    public Page<Maintenance> getAllMaintenance(Pageable pageable) {
        return maintenanceRepository.findAll(pageable);
    }

    public Maintenance getMaintenance(int id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new MaintenanceNotFoundException("Maintenance not found"));
    }

    public void removeMaintenance(int id) {
        if (maintenanceRepository.existsById(id)) {
            maintenanceRepository.deleteById(id);
            log.info("Maintenance deleted: maintenanceId={}", id);
        } else {
            throw new MaintenanceNotFoundException("Maintenance not found");
        }
    }

    @Transactional
    public Maintenance updateMaintenance(int id, MaintenanceRequest request) {
        Maintenance maintenance = maintenanceRepository.findById(id)
                .orElseThrow(() -> new MaintenanceNotFoundException(
                        "Maintenance not found.Kindly verify the details"));
        Car car = carRepository.findByIdForUpdate(request.getCarId())
                .orElseThrow(() -> new CarNotFoundException("Car with the requested id was not found."));

        LocalDate startDate = request.getStartDate();
        LocalDate endDate = request.getEndDate();
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }
        if (maintenanceRepository.checkMaintenanceOverlapExcludingId(car.getId(), id, startDate, endDate)) {
            throw new CarNotAvailableException("Car already has maintenance during the selected dates");
        }
        if (rentalRepository.checkOverlap(request.getCarId(), startDate, endDate)) {
            throw new CarNotAvailableException(
                    "The car is not available to rent.Please try selecting other dates");
        }

        maintenance.setCar(car);
        maintenance.setStartDate(startDate);
        maintenance.setEndDate(endDate);
        maintenance.setDescription(request.getDescription());
        Maintenance saved = maintenanceRepository.save(maintenance);
        log.info("Maintenance updated: maintenanceId={} carId={} startDate={} endDate={}",
                saved.getId(), car.getId(), startDate, endDate);
        return saved;
    }
}
