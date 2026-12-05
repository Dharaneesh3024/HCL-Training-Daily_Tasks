package com.carrental.dto;

public class CarUtilisationReport {

    private int carId;
    private String brand;
    private String model;
    private Integer branchId;
    private String branchName;
    private long totalDays;
    private long bookedDays;
    private double utilisationPercentage;
    private int rentalCount;
    private double totalRevenue;

    public CarUtilisationReport(int carId, String brand, String model,
                                Integer branchId, String branchName,
                                long totalDays, long bookedDays,
                                double utilisationPercentage, int rentalCount,
                                double totalRevenue) {
        this.carId = carId;
        this.brand = brand;
        this.model = model;
        this.branchId = branchId;
        this.branchName = branchName;
        this.totalDays = totalDays;
        this.bookedDays = bookedDays;
        this.utilisationPercentage = utilisationPercentage;
        this.rentalCount = rentalCount;
        this.totalRevenue = totalRevenue;
    }

    public int getCarId() {
        return carId;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public Integer getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public long getTotalDays() {
        return totalDays;
    }

    public long getBookedDays() {
        return bookedDays;
    }

    public double getUtilisationPercentage() {
        return utilisationPercentage;
    }

    public int getRentalCount() {
        return rentalCount;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }
}
