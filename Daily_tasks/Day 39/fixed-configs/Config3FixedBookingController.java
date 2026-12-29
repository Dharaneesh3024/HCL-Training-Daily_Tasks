package com.dharan.day39.fixed;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/bookings")
public class Config3FixedBookingController {

    private final BookingService service;

    public Config3FixedBookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsBooking(#bookingId))")
    public BookingResponse getBooking(@PathVariable int bookingId) {
        return service.findById(bookingId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsCustomer(#request.customerId()))")
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        BookingResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PostMapping("/{bookingId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsBooking(#bookingId))")
    public BookingResponse cancel(@PathVariable int bookingId) {
        return service.cancel(bookingId);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsCustomer(#customerId))")
    public PageResponse<BookingResponse> byCustomer(
            @PathVariable int customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.findByCustomer(customerId, page, size);
    }
}
