package com.dharan.rental.model;

import java.time.LocalDate;

public record Pickup(int bookingId, String staffName, LocalDate date, int odometerKm, int fuelPercent) {
}
