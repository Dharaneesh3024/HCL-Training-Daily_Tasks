package com.dharan.aivalidation.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record Booking(int id, String customer, String branch, String category, LocalDate start, LocalDate end,
                      BigDecimal amount, BookingStatus status) {

    public int days() {
        return (int) ChronoUnit.DAYS.between(start, end);
    }
}
