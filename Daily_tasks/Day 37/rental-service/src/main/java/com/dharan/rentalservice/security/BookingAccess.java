package com.dharan.rentalservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("bookingAccess")
public class BookingAccess {

    public boolean ownsCustomer(Integer customerId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (customerId == null || !(auth instanceof JwtAuthenticationToken jwt)) {
            return false;
        }
        Object claim = jwt.getToken().getClaims().get("customerId");
        return claim instanceof Number number && number.intValue() == customerId;
    }
}
