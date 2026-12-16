package com.dharan.rentalservice.dto;

import java.math.BigDecimal;

public record VehicleResponse(int id, String plate, String model, String category, String branch,
                              BigDecimal dailyRate, boolean active) {
}
