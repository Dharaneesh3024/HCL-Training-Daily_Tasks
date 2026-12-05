package com.carrental.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class MaintenanceRequest {

    @Positive(message = "Car ID must be positive")
    private int carId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotBlank(message = "Maintenance description is required")
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    public MaintenanceRequest() {
    }

    public MaintenanceRequest(int carId, LocalDate startDate, LocalDate endDate, String description) {
        super();
        this.carId = carId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
    }

    public int getCarId() {
        return carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
