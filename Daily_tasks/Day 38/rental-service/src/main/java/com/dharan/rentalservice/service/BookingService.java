package com.dharan.rentalservice.service;

import com.dharan.rentalservice.config.RentalProperties;
import com.dharan.rentalservice.dto.BookingRequest;
import com.dharan.rentalservice.dto.BookingResponse;
import com.dharan.rentalservice.dto.PageResponse;
import com.dharan.rentalservice.mapper.VehicleMapper;
import com.dharan.rentalservice.model.Booking;
import com.dharan.rentalservice.model.BookingStatus;
import com.dharan.rentalservice.model.Customer;
import com.dharan.rentalservice.model.Vehicle;
import com.dharan.rentalservice.repository.BookingRepository;
import com.dharan.rentalservice.repository.CustomerRepository;
import com.dharan.rentalservice.repository.MaintenanceBlockRepository;
import com.dharan.rentalservice.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookingService {

    private static final Map<String, String> SORT_FIELDS = Map.of("id", "id", "startDate", "startDate",
            "rentalAmount", "rentalAmount");

    private final BookingRepository bookings;
    private final VehicleRepository vehicles;
    private final CustomerRepository customers;
    private final MaintenanceBlockRepository blocks;
    private final RentalProperties properties;

    public BookingService(BookingRepository bookings, VehicleRepository vehicles, CustomerRepository customers,
                          MaintenanceBlockRepository blocks, RentalProperties properties) {
        this.bookings = bookings;
        this.vehicles = vehicles;
        this.customers = customers;
        this.blocks = blocks;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> list(int vehicleId, int page, int size, String sortBy, String dir) {
        requireVehicle(vehicleId);
        return PageResponse.of(bookings.findByVehicle(vehicleId, Paging.of(page, size, sortBy, dir, SORT_FIELDS))
                .map(VehicleMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> listByCustomer(int customerId, int page, int size, String sortBy, String dir) {
        if (!customers.existsById(customerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No customer with id " + customerId);
        }
        return PageResponse.of(bookings.findByCustomer(customerId, Paging.of(page, size, sortBy, dir, SORT_FIELDS))
                .map(VehicleMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public BookingResponse get(int vehicleId, int bookingId) {
        Booking booking = bookings.findById(bookingId).filter(b -> b.getVehicle().getId() == vehicleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No booking with id " + bookingId));
        return VehicleMapper.toResponse(booking);
    }

    @Transactional
    public BookingResponse create(int vehicleId, BookingRequest request) {
        Vehicle vehicle = vehicles.findForBooking(vehicleId).orElseThrow(() -> notFound(vehicleId));
        if (!vehicle.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle " + vehicleId + " is not available");
        }
        if (!request.endDate().isAfter(request.startDate())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "End date must be after start date");
        }
        long days = ChronoUnit.DAYS.between(request.startDate(), request.endDate());
        if (days > properties.maxBookingDays()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 1 to " + properties.maxBookingDays()
                    + " days or contact " + properties.supportEmail());
        }
        Customer customer = customers.findById(request.customerId()).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNPROCESSABLE_ENTITY, "No customer with id " + request.customerId()));
        if (blocks.existsByVehicleIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(vehicleId,
                request.endDate(), request.startDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle is under maintenance on those dates");
        }
        if (bookings.existsByVehicleIdAndStatusAndStartDateLessThanAndEndDateGreaterThan(vehicleId,
                BookingStatus.CONFIRMED, request.endDate(), request.startDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vehicle is already booked on those dates");
        }
        BigDecimal amount = vehicle.getDailyRate().multiply(BigDecimal.valueOf(days));
        Booking booking = bookings.saveAndFlush(
                new Booking(vehicle, customer, request.startDate(), request.endDate(), amount));
        return VehicleMapper.toResponse(booking);
    }

    @Transactional
    public BookingResponse cancel(int vehicleId, int bookingId) {
        Booking booking = bookings.findById(bookingId).filter(b -> b.getVehicle().getId() == vehicleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No booking with id " + bookingId));
        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Booking " + bookingId + " is already cancelled");
        }
        booking.setStatus(BookingStatus.CANCELLED);
        return VehicleMapper.toResponse(bookings.saveAndFlush(booking));
    }

    private void requireVehicle(int id) {
        if (!vehicles.existsById(id)) {
            throw notFound(id);
        }
    }

    private static ResponseStatusException notFound(int id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No vehicle with id " + id);
    }
}
