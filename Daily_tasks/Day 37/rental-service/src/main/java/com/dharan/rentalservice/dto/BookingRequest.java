package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record BookingRequest(
        @Schema(description = "Customer making the booking", example = "1") @NotNull Integer customerId,
        @Schema(description = "Pick-up date", example = "2027-01-05") @NotNull LocalDate startDate,
        @Schema(description = "Return date, after the pick-up date", example = "2027-01-08") @NotNull LocalDate endDate) {
}
