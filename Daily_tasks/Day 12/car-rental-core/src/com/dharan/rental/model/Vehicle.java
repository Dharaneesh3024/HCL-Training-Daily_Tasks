package com.dharan.rental.model;

import java.math.BigDecimal;

public abstract class Vehicle implements Comparable<Vehicle> {

    private final int id;
    private final Branch branch;
    private final String plate;
    private final String model;
    private final BigDecimal dailyRate;
    private boolean active = true;

    protected Vehicle(int id, Branch branch, String plate, String model, BigDecimal dailyRate) {
        this.id = id;
        this.branch = branch;
        this.plate = plate;
        this.model = model;
        this.dailyRate = dailyRate;
    }

    public abstract String category();

    public abstract int freeKmPerDay();

    public int getId() {
        return id;
    }

    public Branch getBranch() {
        return branch;
    }

    public String getPlate() {
        return plate;
    }

    public String getModel() {
        return model;
    }

    public BigDecimal getDailyRate() {
        return dailyRate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public int compareTo(Vehicle other) {
        int byRate = dailyRate.compareTo(other.dailyRate);
        return byRate != 0 ? byRate : plate.compareTo(other.plate);
    }

    @Override
    public String toString() {
        return String.format("#%d %-10s %-16s %-9s %-11s Rs %s/day", id, plate, model, category(),
                branch.city(), dailyRate.toPlainString());
    }
}
