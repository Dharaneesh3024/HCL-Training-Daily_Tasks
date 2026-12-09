package com.dharan.rental.model;

import java.math.BigDecimal;

public class Suv extends Vehicle {

    public Suv(int id, Branch branch, String plate, String model, BigDecimal dailyRate) {
        super(id, branch, plate, model, dailyRate);
    }

    @Override
    public String category() {
        return "SUV";
    }

    @Override
    public int freeKmPerDay() {
        return 250;
    }
}
