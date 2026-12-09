package com.dharan.rental.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record ExtraCharge(ChargeType type, BigDecimal amount, String reason) {

    public ExtraCharge {
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
}
