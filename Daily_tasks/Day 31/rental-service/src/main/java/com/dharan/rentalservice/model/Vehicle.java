package com.dharan.rentalservice.model;

import java.math.BigDecimal;

public record Vehicle(int id, String plate, String model, String category, String branch,
                      BigDecimal dailyRate, boolean active) {
}
