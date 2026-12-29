package com.dharan.rental.model;

import java.math.BigDecimal;

public class Sedan extends Vehicle {

    public Sedan(int id, Branch branch, String plate, String model, BigDecimal dailyRate) {
        super(id, branch, plate, model, dailyRate);
    }

    @Override
    public String category() {
        return "Sedan";
    }

    @Override
    public int freeKmPerDay() {
        return 200;
    }
}
