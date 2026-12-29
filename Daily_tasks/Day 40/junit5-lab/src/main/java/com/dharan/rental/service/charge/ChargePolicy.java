package com.dharan.rental.service.charge;

import com.dharan.rental.model.Booking;
import com.dharan.rental.model.ExtraCharge;
import com.dharan.rental.model.Pickup;
import com.dharan.rental.model.VehicleReturn;
import java.util.Optional;

public interface ChargePolicy {

    Optional<ExtraCharge> assess(Booking booking, Pickup pickup, VehicleReturn vehicleReturn);
}
