package com.dharan.rentalservice.security;

import com.dharan.rentalservice.repository.BookingRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("bookingAccess")
public class BookingAccess {

    private final BookingRepository bookings;

    public BookingAccess(BookingRepository bookings) {
        this.bookings = bookings;
    }

    public boolean ownsCustomer(Integer customerId) {
        Integer own = currentCustomerId();
        return own != null && customerId != null && own.intValue() == customerId.intValue();
    }

    public boolean ownsBooking(int vehicleId, int bookingId) {
        Integer own = currentCustomerId();
        return own != null && bookings.existsByIdAndVehicleIdAndCustomerId(bookingId, vehicleId, own);
    }

    private Integer currentCustomerId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwt)) {
            return null;
        }
        Object claim = jwt.getToken().getClaims().get("customerId");
        return claim instanceof Number number ? number.intValue() : null;
    }
}
