package com.dharan.rental.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking {

    private final int id;
    private final Customer customer;
    private final Vehicle vehicle;
    private final LocalDate start;
    private final LocalDate end;
    private final BigDecimal amount;
    private BookingStatus status = BookingStatus.CONFIRMED;

    public Booking(int id, Customer customer, Vehicle vehicle, LocalDate start, LocalDate end, BigDecimal amount) {
        this.id = id;
        this.customer = customer;
        this.vehicle = vehicle;
        this.start = start;
        this.end = end;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public int days() {
        return (int) ChronoUnit.DAYS.between(start, end);
    }

    public boolean overlaps(LocalDate from, LocalDate to) {
        return start.isBefore(to) && end.isAfter(from);
    }

    public int getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("Booking #%d  %s  %s  %s to %s  Rs %s  %s", id, customer.getName(),
                vehicle.getPlate(), start, end, amount.toPlainString(), status);
    }
}
