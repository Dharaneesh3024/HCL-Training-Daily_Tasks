package com.dharan.rental.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VehicleReturn(int bookingId, String staffName, LocalDate date, int odometerKm, int fuelPercent,
                            String notes, BigDecimal damageAmount) {
}
