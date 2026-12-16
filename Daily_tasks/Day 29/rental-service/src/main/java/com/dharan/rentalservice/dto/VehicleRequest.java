package com.dharan.rentalservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record VehicleRequest(
        @NotBlank String plate,
        @NotBlank String model,
        @NotBlank String category,
        @NotBlank String branch,
        @NotNull @DecimalMin("1") BigDecimal dailyRate,
        boolean active) {
}
