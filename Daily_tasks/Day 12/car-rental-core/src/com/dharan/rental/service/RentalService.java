package com.dharan.rental.service;

import com.dharan.rental.exception.BookingStateException;
import com.dharan.rental.exception.InvalidInputException;
import com.dharan.rental.exception.NotFoundException;
import com.dharan.rental.model.Bill;
import com.dharan.rental.model.Booking;
import com.dharan.rental.model.BookingStatus;
import com.dharan.rental.model.Pickup;
import com.dharan.rental.model.VehicleReturn;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class RentalService {

    private final BookingService bookingService;
    private final BillingService billing;
    private final Map<Integer, Pickup> pickups = new HashMap<>();
    private final Map<Integer, VehicleReturn> returns = new HashMap<>();

    public RentalService(BookingService bookingService, BillingService billing) {
        this.bookingService = bookingService;
        this.billing = billing;
    }

    public Pickup recordPickup(int bookingId, String staff, LocalDate date, int odometerKm, int fuelPercent)
            throws InvalidInputException, NotFoundException, BookingStateException {
        Booking booking = bookingService.find(bookingId);
        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new BookingStateException("Booking " + bookingId + " is " + booking.getStatus()
                    + ", only a CONFIRMED booking can be picked up");
        }
        requireText(staff, "Staff name");
        requireReading(odometerKm, fuelPercent);
        Pickup pickup = new Pickup(bookingId, staff.trim(), date, odometerKm, fuelPercent);
        pickups.put(bookingId, pickup);
        booking.setStatus(BookingStatus.ACTIVE);
        return pickup;
    }

    public Bill recordReturn(int bookingId, String staff, LocalDate date, int odometerKm, int fuelPercent,
                             String notes, BigDecimal damageAmount)
            throws InvalidInputException, NotFoundException, BookingStateException {
        Booking booking = bookingService.find(bookingId);
        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw new BookingStateException("Booking " + bookingId + " is " + booking.getStatus()
                    + ", only an ACTIVE booking can be returned");
        }
        Pickup pickup = pickups.get(bookingId);
        requireText(staff, "Staff name");
        requireReading(odometerKm, fuelPercent);
        if (odometerKm < pickup.odometerKm()) {
            throw new InvalidInputException("Return odometer cannot be lower than the pickup reading of "
                    + pickup.odometerKm());
        }
        if (date.isBefore(pickup.date())) {
            throw new InvalidInputException("Return date cannot be before the pickup date " + pickup.date());
        }
        if (damageAmount.signum() < 0) {
            throw new InvalidInputException("Damage amount cannot be negative");
        }
        String cleanedNotes = notes == null || notes.isBlank() ? "No remarks" : notes.trim();
        VehicleReturn vehicleReturn = new VehicleReturn(bookingId, staff.trim(), date, odometerKm, fuelPercent,
                cleanedNotes, damageAmount);
        returns.put(bookingId, vehicleReturn);
        booking.setStatus(BookingStatus.COMPLETED);
        return billing.bill(booking, pickup, vehicleReturn);
    }

    private static void requireText(String value, String label) throws InvalidInputException {
        if (value == null || value.isBlank()) {
            throw new InvalidInputException(label + " is required");
        }
    }

    private static void requireReading(int odometerKm, int fuelPercent) throws InvalidInputException {
        if (odometerKm < 0) {
            throw new InvalidInputException("Odometer cannot be negative");
        }
        if (fuelPercent < 0 || fuelPercent > 100) {
            throw new InvalidInputException("Fuel must be between 0 and 100 percent");
        }
    }
}
