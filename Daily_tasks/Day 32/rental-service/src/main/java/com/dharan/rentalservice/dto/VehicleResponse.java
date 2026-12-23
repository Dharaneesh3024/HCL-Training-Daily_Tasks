package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

public record VehicleResponse(
        @Schema(example = "6") int id,
        @Schema(example = "TN09ZZ0001") String plate,
        @Schema(example = "Tata Nexon") String model,
        @Schema(example = "SUV") String category,
        @Schema(example = "Chennai Central") String branch,
        @Schema(example = "2800") BigDecimal dailyRate,
        @Schema(example = "true") boolean active) {
}
