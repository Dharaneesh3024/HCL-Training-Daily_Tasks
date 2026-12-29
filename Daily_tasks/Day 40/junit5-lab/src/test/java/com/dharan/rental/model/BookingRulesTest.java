package com.dharan.rental.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Booking and ExtraCharge rules")
class BookingRulesTest {

    private Booking booking;

    @BeforeEach
    void setUp() {
        Branch branch = new Branch(1, "Chennai Central", "Chennai");
        Customer customer = new Customer(1, "Divya", "9876543211");
        Vehicle sedan = new Sedan(1, branch, "TN01CD5678", "Hyundai Verna", new BigDecimal("2200"));
        booking = new Booking(
                10,
                customer,
                sedan,
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 7, 15),
                new BigDecimal("11000"));
    }

    @Test
    @DisplayName("days returns exact date span and rounds amount to 2 decimals")
    void daysAndRounding() {
        assertAll(
                () -> assertEquals(5, booking.days()),
                () -> assertEquals(new BigDecimal("11000.00"), booking.getAmount()),
                () -> assertEquals(BookingStatus.CONFIRMED, booking.getStatus()));
    }

    @Test
    @DisplayName("overlaps treats touching boundaries as non-overlapping")
    void overlapsBoundaryBehavior() {
        assertAll(
                () -> assertFalse(booking.overlaps(LocalDate.of(2026, 7, 5), LocalDate.of(2026, 7, 10))),
                () -> assertFalse(booking.overlaps(LocalDate.of(2026, 7, 15), LocalDate.of(2026, 7, 20))),
                () -> assertTrue(booking.overlaps(LocalDate.of(2026, 7, 9), LocalDate.of(2026, 7, 11))),
                () -> assertTrue(booking.overlaps(LocalDate.of(2026, 7, 12), LocalDate.of(2026, 7, 14))),
                () -> assertTrue(booking.overlaps(LocalDate.of(2026, 7, 14), LocalDate.of(2026, 7, 18))));
    }

    @Test
    @DisplayName("ExtraCharge normalises amount scale with HALF_UP rounding")
    void extraChargeRounding() {
        ExtraCharge charge = new ExtraCharge(ChargeType.DAMAGE, new BigDecimal("499.995"), "Scratched bumper");
        assertEquals(new BigDecimal("500.00"), charge.amount());
    }
}
