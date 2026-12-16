package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record MaintenanceBlockRequest(
        @Schema(description = "First day of maintenance", example = "2026-12-20") @NotNull LocalDate startDate,
        @Schema(description = "Last day of maintenance, not before the start", example = "2026-12-22") @NotNull LocalDate endDate,
        @Schema(description = "Why the vehicle is blocked", example = "Service") @NotBlank @Size(max = 200) String reason) {
}
