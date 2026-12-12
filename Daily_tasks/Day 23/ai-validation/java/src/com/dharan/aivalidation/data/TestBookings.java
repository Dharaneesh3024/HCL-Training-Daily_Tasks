package com.dharan.aivalidation.data;

import com.dharan.aivalidation.model.Booking;
import com.dharan.aivalidation.model.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class TestBookings {

    private TestBookings() {
    }

    public static List<Booking> all() {
        return List.of(
                booking(1, "Arun", "Chennai", "Hatchback", "2026-01-01", "2026-01-04", 5400, BookingStatus.COMPLETED),
                booking(2, "Arun", "Chennai", "Sedan", "2026-01-10", "2026-01-12", 5200, BookingStatus.COMPLETED),
                booking(3, "Divya", "Coimbatore", "SUV", "2026-01-05", "2026-01-10", 15000, BookingStatus.COMPLETED),
                booking(4, "Meena", "Chennai", "SUV", "2026-01-15", "2026-01-18", 9600, BookingStatus.ACTIVE),
                booking(5, "Meena", "Madurai", "Sedan", "2026-02-01", "2026-02-05", 10000, BookingStatus.COMPLETED),
                booking(6, "Karthik", "Madurai", "Hatchback", "2026-02-03", "2026-02-04", 1800, BookingStatus.CANCELLED),
                booking(7, "Sneha", "Coimbatore", "Hatchback", "2026-02-10", "2026-02-15", 9000, BookingStatus.COMPLETED),
                booking(8, "Sneha", "Coimbatore", "SUV", "2026-02-20", "2026-02-22", 6200, BookingStatus.COMPLETED),
                booking(9, "Vikram", "Chennai", "Sedan", "2026-03-01", "2026-03-06", 13000, BookingStatus.CANCELLED),
                booking(10, "Divya", "Madurai", "Hatchback", "2026-03-10", "2026-03-12", 3600, BookingStatus.COMPLETED));
    }

    private static Booking booking(int id, String customer, String branch, String category, String start,
                                   String end, int amount, BookingStatus status) {
        return new Booking(id, customer, branch, category, LocalDate.parse(start), LocalDate.parse(end),
                BigDecimal.valueOf(amount), status);
    }
}
