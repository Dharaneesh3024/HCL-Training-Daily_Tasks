package com.dharan.rental.service.charge;

import com.dharan.rental.model.Booking;
import com.dharan.rental.model.ChargeType;
import com.dharan.rental.model.ExtraCharge;
import com.dharan.rental.model.Pickup;
import com.dharan.rental.model.VehicleReturn;
import java.math.BigDecimal;
import java.util.Optional;

public class FuelPolicy implements ChargePolicy {

    private static final BigDecimal RATE_PER_PERCENT = BigDecimal.TEN;

    @Override
    public Optional<ExtraCharge> assess(Booking booking, Pickup pickup, VehicleReturn vehicleReturn) {
        int missing = pickup.fuelPercent() - vehicleReturn.fuelPercent();
        if (missing <= 0) {
            return Optional.empty();
        }
        return Optional.of(new ExtraCharge(ChargeType.FUEL, RATE_PER_PERCENT.multiply(BigDecimal.valueOf(missing)),
                missing + "% less fuel than at pickup"));
    }
}
