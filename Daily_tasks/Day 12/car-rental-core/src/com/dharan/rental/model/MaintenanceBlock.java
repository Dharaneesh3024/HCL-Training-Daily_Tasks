package com.dharan.rental.model;

import java.time.LocalDate;

public record MaintenanceBlock(int vehicleId, LocalDate from, LocalDate to, String reason) {

    public boolean overlaps(LocalDate start, LocalDate end) {
        return from.isBefore(end) && to.isAfter(start);
    }
}
