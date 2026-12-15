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

import com.carrental.dto.BranchUtilisationReport;
import com.carrental.dto.CarUtilisationReport;
import com.carrental.model.PickupInspectionRequest;
import com.carrental.model.Rental;
import com.carrental.model.RentalRequest;
import com.carrental.model.RentalReturnRequest;
import com.carrental.service.RentalService;
import com.carrental.util.PaginationUtils;

import jakarta.validation.Valid;

@RestController
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping("/api/rentals")
    public List<Rental> getAllRentals() {
        return rentalService.getAllRentals();
    }

    @GetMapping("/api/rentals/paged")
    public ResponseEntity<Page<Rental>> getAllRentalsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(rentalService.getAllRentals(
                PaginationUtils.createPageable(
                        page, size, sortBy, direction,
                        Set.of("id", "startDate", "endDate", "status", "totalAmount"))));
    }

    @PostMapping("/api/rentals")
    public ResponseEntity<Rental> createRental(@Valid @RequestBody RentalRequest request) {
        Rental rental = rentalService.rentCar(
                request.getCustomerId(),
                request.getCarId(),
                request.getStartDate(),
                request.getEndDate());
        return ResponseEntity.status(HttpStatus.CREATED).body(rental);
    }

    @PutMapping("/api/rentals/{id}/return")
    public ResponseEntity<Rental> returnCar(@PathVariable int id, @Valid @RequestBody RentalReturnRequest request) {
        Rental rental = rentalService.returnCar(id, request);
        return ResponseEntity.ok(rental);
    }

    @GetMapping("/api/rentals/utilisation/{carId}")
    public ResponseEntity<Double> getUtilisation(
            @PathVariable int carId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        double utilisation = rentalService.getUtilisation(carId, startDate, endDate);
        return ResponseEntity.ok(utilisation);
    }

    @GetMapping("/api/rentals/utilisation/cars")
    public ResponseEntity<List<CarUtilisationReport>> getCarUtilisationReports(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return ResponseEntity.ok(rentalService.getCarUtilisationReports(startDate, endDate));
    }

    @GetMapping("/api/rentals/utilisation/branches")
    public ResponseEntity<List<BranchUtilisationReport>> getBranchUtilisationReports(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return ResponseEntity.ok(rentalService.getBranchUtilisationReports(startDate, endDate));
    }

    @GetMapping("/api/rentals/utilisation/branch/{branchId}")
    public ResponseEntity<BranchUtilisationReport> getBranchUtilisationReport(
            @PathVariable int branchId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return ResponseEntity.ok(rentalService.getBranchUtilisationReport(branchId, startDate, endDate));
    }

    @PutMapping("/api/rentals/{id}/pickup")
    public ResponseEntity<Rental> recordPickupInspection(
            @PathVariable int id,
            @Valid @RequestBody PickupInspectionRequest request) {
        Rental rental = rentalService.recordPickupInspection(id, request);
        return ResponseEntity.ok(rental);
    }

    @GetMapping("/api/rentals/{id}")
    public ResponseEntity<Rental> getRental(@PathVariable int id) {
        Rental rental = rentalService.getRental(id);
        return ResponseEntity.ok(rental);
    }

    @DeleteMapping("/api/rentals/{id}")
    public ResponseEntity<Void> deleteRental(@PathVariable int id) {
        rentalService.deleteRental(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/rentals/my")
    public List<Rental> getMyRentals() {
        return rentalService.getMyRentals();
    }

    @GetMapping("/api/rentals/my/paged")
    public ResponseEntity<Page<Rental>> getMyRentalsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(rentalService.getMyRentals(
                PaginationUtils.createPageable(
                        page, size, sortBy, direction,
                        Set.of("id", "startDate", "endDate", "status", "totalAmount"))));
    }

    @PutMapping("/api/rentals/{id}/cancel")
    public ResponseEntity<Rental> cancelRental(@PathVariable int id) {
        Rental rental = rentalService.cancelRental(id);
        return ResponseEntity.ok(rental);
    }
}
