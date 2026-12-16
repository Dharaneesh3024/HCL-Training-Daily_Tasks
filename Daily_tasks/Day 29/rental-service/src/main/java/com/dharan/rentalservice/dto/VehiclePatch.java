package com.dharan.rentalservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record VehiclePatch(
        @Pattern(regexp = ".*\\S.*") String plate,
        @Pattern(regexp = ".*\\S.*") String model,
        @Pattern(regexp = ".*\\S.*") String category,
        @Pattern(regexp = ".*\\S.*") String branch,
        @DecimalMin("1") BigDecimal dailyRate,
        Boolean active) {
}
