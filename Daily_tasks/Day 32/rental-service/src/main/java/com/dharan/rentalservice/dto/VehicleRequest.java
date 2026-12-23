package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.dharan.rentalservice.validation.ValidPlate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record VehicleRequest(
        @Schema(description = "Registration plate", example = "TN09ZZ0001") @NotBlank @ValidPlate String plate,
        @Schema(description = "Model name", example = "Tata Nexon") @NotBlank @Size(max = 50) String model,
        @Schema(description = "Hatchback, Sedan, SUV and so on", example = "SUV") @NotBlank @Size(max = 30) String category,
        @Schema(description = "Branch the vehicle belongs to", example = "Chennai Central") @NotBlank @Size(max = 60) String branch,
        @Schema(description = "Rate per day in rupees", example = "2800") @NotNull @DecimalMin("1") @DecimalMax("100000") @Digits(integer = 6, fraction = 2) BigDecimal dailyRate,
        @Schema(description = "Inactive vehicles are hidden from the list", example = "true") boolean active) {
}
