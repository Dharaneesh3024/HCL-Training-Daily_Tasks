package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BookingResponse(
        @Schema(example = "1") int id,
        @Schema(example = "1") int vehicleId,
        @Schema(example = "1") int customerId,
        @Schema(example = "2027-01-05") LocalDate startDate,
        @Schema(example = "2027-01-08") LocalDate endDate,
        @Schema(example = "CONFIRMED") String status,
        @Schema(description = "Daily rate times the number of days", example = "5400") BigDecimal rentalAmount) {
}
