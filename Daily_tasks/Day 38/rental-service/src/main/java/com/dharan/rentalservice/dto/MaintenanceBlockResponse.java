package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

public record MaintenanceBlockResponse(
        @Schema(example = "1") int id,
        @Schema(example = "1") int vehicleId,
        @Schema(example = "2026-12-20") LocalDate startDate,
        @Schema(example = "2026-12-22") LocalDate endDate,
        @Schema(example = "Service") String reason) {
}
