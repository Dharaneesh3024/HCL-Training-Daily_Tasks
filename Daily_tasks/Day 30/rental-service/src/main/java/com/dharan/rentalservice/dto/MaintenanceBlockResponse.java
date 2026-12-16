package com.dharan.rentalservice.dto;

import java.time.LocalDate;

public record MaintenanceBlockResponse(int id, int vehicleId, LocalDate startDate, LocalDate endDate, String reason) {
}
