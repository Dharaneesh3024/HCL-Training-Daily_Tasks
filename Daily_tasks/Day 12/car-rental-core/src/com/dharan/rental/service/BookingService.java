package com.dharan.rental.service;

import com.dharan.rental.exception.InvalidLicenceException;
import com.dharan.rental.exception.NotFoundException;
import com.dharan.rental.exception.RentalException;
import com.dharan.rental.exception.VehicleUnavailableException;
import com.dharan.rental.model.Booking;
import com.dharan.rental.model.Customer;
import com.dharan.rental.model.DrivingLicence;
import com.dharan.rental.model.Vehicle;
import com.dharan.rental.repository.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class BookingService {

    private static final Pattern LICENCE_FORMAT = Pattern.compile("[A-Z]{2}[0-9]{13}");

    private final Repository<Customer, Integer> customers;
    private final Repository<Vehicle, Integer> vehicles;
    private final Repository<Booking, Integer> bookings;
    private final AvailabilityService availability;

    public BookingService(Repository<Customer, Integer> customers, Repository<Vehicle, Integer> vehicles,
                          Repository<Booking, Integer> bookings, AvailabilityService availability) {
        this.customers = customers;
        this.vehicles = vehicles;
        this.bookings = bookings;
        this.availability = availability;
    }

    public void registerLicence(int customerId, String number, LocalDate expiry) throws RentalException {
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new NotFoundException("No customer with id " + customerId));
        String cleaned = number == null ? "" : number.trim().toUpperCase();
        if (!LICENCE_FORMAT.matcher(cleaned).matches()) {
            throw new InvalidLicenceException("Licence number must be 2 letters followed by 13 digits");
        }
        if (expiry == null || !expiry.isAfter(LocalDate.now())) {
            throw new InvalidLicenceException("Licence has already expired");
        }
        customer.setLicence(new DrivingLicence(cleaned, expiry));
    }

    public Booking book(int customerId, int vehicleId, LocalDate start, LocalDate end) throws RentalException {
        AvailabilityService.validatePeriod(start, end);
        Customer customer = customers.findById(customerId)
                .orElseThrow(() -> new NotFoundException("No customer with id " + customerId));
        Vehicle vehicle = vehicles.findById(vehicleId)
                .orElseThrow(() -> new NotFoundException("No vehicle with id " + vehicleId));

        DrivingLicence licence = customer.getLicence()
                .orElseThrow(() -> new InvalidLicenceException(customer.getName() + " has not uploaded licence details"));
        if (!licence.expiry().isAfter(end)) {
            throw new InvalidLicenceException("Licence expires on " + licence.expiry() + ", before the rental ends");
        }
        if (!vehicle.isActive() || !availability.isFree(vehicle, start, end)) {
            throw new VehicleUnavailableException(vehicle.getPlate() + " is not available for " + start + " to " + end);
        }

        Booking probe = new Booking(bookings.nextId(), customer, vehicle, start, end, BigDecimal.ZERO);
        BigDecimal amount = vehicle.getDailyRate().multiply(BigDecimal.valueOf(probe.days()));
        Booking booking = new Booking(probe.getId(), customer, vehicle, start, end, amount);
        bookings.save(booking);
        return booking;
    }

    public Booking find(int bookingId) throws NotFoundException {
        return bookings.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("No booking with id " + bookingId));
    }
}
