package com.dharan.rentalservice.dto;

import com.dharan.rentalservice.validation.ValidPlate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record VehicleRequest(
        @NotBlank @ValidPlate String plate,
        @NotBlank @Size(max = 60) String model,
        @NotBlank @Size(max = 30) String category,
        @NotBlank @Size(max = 40) String branch,
        @NotNull @DecimalMin("1") @DecimalMax("100000") BigDecimal dailyRate,
        boolean active) {
}
