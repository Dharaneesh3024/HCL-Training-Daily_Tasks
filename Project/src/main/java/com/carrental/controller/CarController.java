package com.carrental.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.model.Car;
import com.carrental.service.CarService;
import com.carrental.util.PaginationUtils;

import jakarta.validation.Valid;

@RestController
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping("/api/cars")
    public List<Car> getCars() {
        return carService.getAllCars();
    }

    @GetMapping("/api/cars/paged")
    public ResponseEntity<Page<Car>> getCarsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return ResponseEntity.ok(carService.getAllCars(
                PaginationUtils.createPageable(
                        page, size, sortBy, direction,
                        Set.of("id", "brand", "model", "pricePerDay", "available"))));
    }

    @GetMapping("/api/cars/{id}")
    public ResponseEntity<Car> getCar(@PathVariable int id) {
        Car car = carService.getCar(id);
        return ResponseEntity.status(HttpStatus.OK).body(car);
    }

    @PostMapping("/api/cars")
    public ResponseEntity<Car> addCar(@Valid @RequestBody Car car) {
        Car savedCar = carService.addCar(car);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCar);
    }

    @PutMapping("/api/cars/{id}")
    public ResponseEntity<Car> updateCar(@PathVariable int id, @Valid @RequestBody Car car) {
        Car updatedCar = carService.updateCar(id, car);
        return ResponseEntity.ok(updatedCar);
    }

    @PutMapping("/api/cars/{carId}/branch/{branchId}")
    public ResponseEntity<Car> assignCarToBranch(
            @PathVariable int carId,
            @PathVariable int branchId) {
        return ResponseEntity.ok(carService.assignCarToBranch(carId, branchId));
    }

    @DeleteMapping("/api/cars/{id}")
    public ResponseEntity<Void> deleteCar(@PathVariable int id) {
        carService.deleteCar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/cars/available")
    public List<Car> getAvailableCars(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) Integer branchId) {
        return carService.getAvailableCars(startDate, endDate, branchId);
    }

    @GetMapping("/api/cars/branch/{branchId}")
    public ResponseEntity<List<Car>> getCarsByBranch(@PathVariable int branchId) {
        return ResponseEntity.ok(carService.getCarsByBranch(branchId));
    }

    @GetMapping("/api/cars/branch/{branchId}/available")
    public ResponseEntity<List<Car>> getAvailableCarsByBranch(@PathVariable int branchId) {
        return ResponseEntity.ok(carService.getAvailableCarsByBranch(branchId));
    }

    @GetMapping("/api/cars/branch/{branchId}/available-by-dates")
    public ResponseEntity<List<Car>> getAvailableCarsByBranchAndDates(
            @PathVariable("branchId") int branchId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
    	
        return ResponseEntity.ok(
                carService.getAvailableCarsByBranchAndDates(branchId, startDate, endDate));
    }
}
