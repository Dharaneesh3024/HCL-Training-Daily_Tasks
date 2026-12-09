package com.dharan.rental.model;

import java.math.BigDecimal;

public class Hatchback extends Vehicle {

    public Hatchback(int id, Branch branch, String plate, String model, BigDecimal dailyRate) {
        super(id, branch, plate, model, dailyRate);
    }

    @Override
    public String category() {
        return "Hatchback";
    }

    @Override
    public int freeKmPerDay() {
        return 150;
    }
}
