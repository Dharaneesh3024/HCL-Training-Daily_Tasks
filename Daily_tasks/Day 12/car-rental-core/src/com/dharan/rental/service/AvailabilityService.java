package com.dharan.rental.service;

import com.dharan.rental.exception.InvalidInputException;
import com.dharan.rental.model.Booking;
import com.dharan.rental.model.BookingStatus;
import com.dharan.rental.model.MaintenanceBlock;
import com.dharan.rental.model.Vehicle;
import com.dharan.rental.repository.Repository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AvailabilityService {

    private final Repository<Vehicle, Integer> vehicles;
    private final Repository<Booking, Integer> bookings;
    private final List<MaintenanceBlock> blocks = new ArrayList<>();

    public AvailabilityService(Repository<Vehicle, Integer> vehicles, Repository<Booking, Integer> bookings) {
        this.vehicles = vehicles;
        this.bookings = bookings;
    }

    public void block(MaintenanceBlock block) {
        blocks.add(block);
    }

    public List<Vehicle> search(LocalDate start, LocalDate end, String city) throws InvalidInputException {
        validatePeriod(start, end);
        return vehicles.findAll().stream()
                .filter(Vehicle::isActive)
                .filter(v -> city == null || city.isBlank() || v.getBranch().city().equalsIgnoreCase(city.trim()))
                .filter(v -> isFree(v, start, end))
                .sorted()
                .toList();
    }

    public boolean isFree(Vehicle vehicle, LocalDate start, LocalDate end) {
        boolean booked = bookings.findAll().stream()
                .filter(b -> b.getVehicle().getId() == vehicle.getId())
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED && b.getStatus() != BookingStatus.COMPLETED)
                .anyMatch(b -> b.overlaps(start, end));
        boolean inMaintenance = blocks.stream()
                .filter(m -> m.vehicleId() == vehicle.getId())
                .anyMatch(m -> m.overlaps(start, end));
        return !booked && !inMaintenance;
    }

    public static void validatePeriod(LocalDate start, LocalDate end) throws InvalidInputException {
        if (start == null || end == null) {
            throw new InvalidInputException("Both dates are required");
        }
        if (!end.isAfter(start)) {
            throw new InvalidInputException("End date must be after the start date");
        }
    }
}
