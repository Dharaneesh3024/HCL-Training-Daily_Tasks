package com.dharan.fees;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FeeCalculator {

    private static final int MAX_DAYS = 30;
    private static final BigDecimal WEEKLY_MULTIPLIER = new BigDecimal("0.90");
    private static final BigDecimal LONG_TERM_MULTIPLIER = new BigDecimal("0.85");
    private static final BigDecimal MEMBER_MULTIPLIER = new BigDecimal("0.95");
    private static final BigDecimal LATE_FEE_MULTIPLIER = new BigDecimal("1.50");

    public BigDecimal calculateTotal(int days, BigDecimal dailyRate, boolean isMember) {
        if (days <= 0 || days > MAX_DAYS) {
            throw new IllegalArgumentException("Days must be between 1 and " + MAX_DAYS);
        }
        validateRate(dailyRate);

        BigDecimal base = dailyRate.multiply(BigDecimal.valueOf(days));
        BigDecimal discounted = applyDurationDiscount(base, days);
        if (isMember) {
            discounted = discounted.multiply(MEMBER_MULTIPLIER);
        }
        return discounted.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateLateFee(BigDecimal dailyRate, long lateDays) {
        validateRate(dailyRate);
        if (lateDays < 0) {
            throw new IllegalArgumentException("Late days cannot be negative");
        }
        if (lateDays == 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return dailyRate.multiply(LATE_FEE_MULTIPLIER)
                .multiply(BigDecimal.valueOf(lateDays))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal applyDurationDiscount(BigDecimal base, int days) {
        if (days >= 14) {
            return base.multiply(LONG_TERM_MULTIPLIER);
        }
        if (days >= 7) {
            return base.multiply(WEEKLY_MULTIPLIER);
        }
        return base;
    }

    private static void validateRate(BigDecimal dailyRate) {
        if (dailyRate == null || dailyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Daily rate must be positive");
        }
    }
}
