package com.carrental.dto;

public class BranchUtilisationReport {

    private int branchId;
    private String branchName;
    private String city;
    private int totalCars;
    private int activeRentalsCount;
    private int completedRentalsCount;
    private long totalBookedDays;
    private long totalAvailableCarDays;
    private double averageUtilisationPercentage;
    private double totalRevenue;
    private double totalExtraCharges;

    public BranchUtilisationReport(int branchId, String branchName, String city,
                                   int totalCars, int activeRentalsCount,
                                   int completedRentalsCount, long totalBookedDays,
                                   long totalAvailableCarDays,
                                   double averageUtilisationPercentage,
                                   double totalRevenue, double totalExtraCharges) {
        this.branchId = branchId;
        this.branchName = branchName;
        this.city = city;
        this.totalCars = totalCars;
        this.activeRentalsCount = activeRentalsCount;
        this.completedRentalsCount = completedRentalsCount;
        this.totalBookedDays = totalBookedDays;
        this.totalAvailableCarDays = totalAvailableCarDays;
        this.averageUtilisationPercentage = averageUtilisationPercentage;
        this.totalRevenue = totalRevenue;
        this.totalExtraCharges = totalExtraCharges;
    }

    public int getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public String getCity() {
        return city;
    }

    public int getTotalCars() {
        return totalCars;
    }

    public int getActiveRentalsCount() {
        return activeRentalsCount;
    }

    public int getCompletedRentalsCount() {
        return completedRentalsCount;
    }

    public long getTotalBookedDays() {
        return totalBookedDays;
    }

    public long getTotalAvailableCarDays() {
        return totalAvailableCarDays;
    }

    public double getAverageUtilisationPercentage() {
        return averageUtilisationPercentage;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public double getTotalExtraCharges() {
        return totalExtraCharges;
    }
}
