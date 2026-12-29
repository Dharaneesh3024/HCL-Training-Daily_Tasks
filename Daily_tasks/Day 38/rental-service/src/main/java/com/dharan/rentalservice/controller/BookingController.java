package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.dto.BookingRequest;
import com.dharan.rentalservice.dto.BookingResponse;
import com.dharan.rentalservice.dto.PageResponse;
import com.dharan.rentalservice.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@RequestMapping("/api/v1/vehicles/{vehicleId}/bookings")
@Tag(name = "Bookings", description = "Reserve a vehicle for a date range")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List the bookings of a vehicle", description = "A page of bookings sorted by id, startDate or rentalAmount. Page size is 1 to 50.")
    @ApiResponse(responseCode = "200", description = "A page of bookings")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public PageResponse<BookingResponse> list(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable("vehicleId") int vehicleId,
            @Parameter(description = "Page number, starting at 0", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Bookings per page", example = "10") @RequestParam(name = "size", defaultValue = "10") int size,
            @Parameter(description = "id, startDate or rentalAmount", example = "startDate") @RequestParam(name = "sortBy", defaultValue = "id") String sortBy,
            @Parameter(description = "asc or desc", example = "asc") @RequestParam(name = "dir", defaultValue = "asc") String dir) {
        return service.list(vehicleId, page, size, sortBy, dir);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsCustomer(#request.customerId()))")
    @Operation(summary = "Book a vehicle", description = "Checks maintenance blocks and other bookings, then stores the booking. The vehicle row carries a version, so two requests for the same vehicle at the same moment cannot both succeed: the second gets 409.")
    @ApiResponse(responseCode = "201", description = "Booking created",
            headers = @Header(name = "Location", description = "URL of the new booking",
                    schema = @Schema(type = "string", example = "/api/v1/vehicles/1/bookings/1")))
    @ApiResponse(responseCode = "400", ref = "#/components/responses/ValidationFailed")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "422", ref = "#/components/responses/Unprocessable")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public ResponseEntity<BookingResponse> create(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable("vehicleId") int vehicleId,
            @Valid @RequestBody BookingRequest request) {
        BookingResponse created = service.create(vehicleId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsBooking(#vehicleId, #bookingId))")
    @Operation(summary = "Get a booking")
    @ApiResponse(responseCode = "200", description = "The booking")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public BookingResponse get(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable("vehicleId") int vehicleId,
            @Parameter(description = "Booking id", example = "1") @PathVariable("bookingId") int bookingId) {
        return service.get(vehicleId, bookingId);
    }

    @PostMapping("/{bookingId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsBooking(#vehicleId, #bookingId))")
    @Operation(summary = "Cancel a booking", description = "The dates become free again.")
    @ApiResponse(responseCode = "200", description = "The cancelled booking")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "409", ref = "#/components/responses/Conflict")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public BookingResponse cancel(
            @Parameter(description = "Vehicle id", example = "1") @PathVariable("vehicleId") int vehicleId,
            @Parameter(description = "Booking id", example = "1") @PathVariable("bookingId") int bookingId) {
        return service.cancel(vehicleId, bookingId);
    }
}
