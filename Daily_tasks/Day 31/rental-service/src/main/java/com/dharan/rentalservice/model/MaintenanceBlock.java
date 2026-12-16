package com.dharan.rentalservice.model;

import java.time.LocalDate;

public record MaintenanceBlock(int id, int vehicleId, LocalDate startDate, LocalDate endDate, String reason) {
}
