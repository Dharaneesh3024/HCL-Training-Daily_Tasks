package com.dharan.rental.model;

import java.math.BigDecimal;
import java.util.List;

public record Bill(Booking booking, BigDecimal rental, List<ExtraCharge> extras) {

    public BigDecimal extrasTotal() {
        return extras.stream().map(ExtraCharge::amount).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public BigDecimal total() {
        return rental.add(extrasTotal());
    }
}
