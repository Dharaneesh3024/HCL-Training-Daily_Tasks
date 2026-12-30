package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record BranchResponse(
        @Schema(example = "1") int id,
        @Schema(example = "Chennai Central") String name,
        @Schema(example = "Chennai") String city,
        @Schema(description = "Vehicles that belong to the branch, active or not", example = "5") int vehicleCount) {
}
