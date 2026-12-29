package com.dharan.rental.service.charge;

import com.dharan.rental.model.Booking;
import com.dharan.rental.model.ChargeType;
import com.dharan.rental.model.ExtraCharge;
import com.dharan.rental.model.Pickup;
import com.dharan.rental.model.VehicleReturn;
import java.math.BigDecimal;
import java.util.Optional;

public class ExcessKmPolicy implements ChargePolicy {

    private static final BigDecimal RATE_PER_KM = new BigDecimal("8");

    @Override
    public Optional<ExtraCharge> assess(Booking booking, Pickup pickup, VehicleReturn vehicleReturn) {
        int driven = vehicleReturn.odometerKm() - pickup.odometerKm();
        int allowed = booking.getVehicle().freeKmPerDay() * booking.days();
        int excess = driven - allowed;
        if (excess <= 0) {
            return Optional.empty();
        }
        return Optional.of(new ExtraCharge(ChargeType.EXCESS_KM, RATE_PER_KM.multiply(BigDecimal.valueOf(excess)),
                excess + " km over the " + allowed + " km allowance"));
    }
}
