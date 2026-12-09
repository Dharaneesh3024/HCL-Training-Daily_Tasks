package com.dharan.rental.service.charge;

import com.dharan.rental.model.Booking;
import com.dharan.rental.model.ChargeType;
import com.dharan.rental.model.ExtraCharge;
import com.dharan.rental.model.Pickup;
import com.dharan.rental.model.VehicleReturn;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class LateFeePolicy implements ChargePolicy {

    private static final BigDecimal PENALTY_FACTOR = new BigDecimal("1.5");

    @Override
    public Optional<ExtraCharge> assess(Booking booking, Pickup pickup, VehicleReturn vehicleReturn) {
        long lateDays = ChronoUnit.DAYS.between(booking.getEnd(), vehicleReturn.date());
        if (lateDays <= 0) {
            return Optional.empty();
        }
        BigDecimal amount = booking.getVehicle().getDailyRate().multiply(PENALTY_FACTOR)
                .multiply(BigDecimal.valueOf(lateDays));
        return Optional.of(new ExtraCharge(ChargeType.LATE_FEE, amount, lateDays + " day(s) late"));
    }
}
