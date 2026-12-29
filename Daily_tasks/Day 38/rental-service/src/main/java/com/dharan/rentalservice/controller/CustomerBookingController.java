package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.dto.BookingResponse;
import com.dharan.rentalservice.dto.PageResponse;
import com.dharan.rentalservice.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/bookings")
@Tag(name = "Bookings", description = "Reserve a vehicle for a date range")
public class CustomerBookingController {

    private final BookingService service;

    public CustomerBookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsCustomer(#customerId))")
    @Operation(summary = "List the bookings of a customer", description = "A page of bookings sorted by id, startDate or rentalAmount. Page size is 1 to 50.")
    @ApiResponse(responseCode = "200", description = "A page of bookings")
    @ApiResponse(responseCode = "400", ref = "#/components/responses/BadRequest")
    @ApiResponse(responseCode = "404", ref = "#/components/responses/NotFound")
    @ApiResponse(responseCode = "401", ref = "#/components/responses/Unauthorized")
    @ApiResponse(responseCode = "403", ref = "#/components/responses/Forbidden")
    @ApiResponse(responseCode = "500", ref = "#/components/responses/InternalError")
    public PageResponse<BookingResponse> list(
            @Parameter(description = "Customer id", example = "1") @PathVariable("customerId") int customerId,
            @Parameter(description = "Page number, starting at 0", example = "0") @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Bookings per page", example = "10") @RequestParam(name = "size", defaultValue = "10") int size,
            @Parameter(description = "id, startDate or rentalAmount", example = "startDate") @RequestParam(name = "sortBy", defaultValue = "id") String sortBy,
            @Parameter(description = "asc or desc", example = "asc") @RequestParam(name = "dir", defaultValue = "asc") String dir) {
        return service.listByCustomer(customerId, page, size, sortBy, dir);
    }
}
