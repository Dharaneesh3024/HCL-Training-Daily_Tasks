package com.dharan.rental.service;

import com.dharan.rental.model.Bill;
import com.dharan.rental.model.Booking;
import com.dharan.rental.model.ChargeType;
import com.dharan.rental.model.ExtraCharge;
import com.dharan.rental.model.Pickup;
import com.dharan.rental.model.VehicleReturn;
import com.dharan.rental.service.charge.ChargePolicy;
import java.util.ArrayList;
import java.util.List;

public class BillingService {

    private final List<ChargePolicy> policies;

    public BillingService(List<ChargePolicy> policies) {
        this.policies = List.copyOf(policies);
    }

    public Bill bill(Booking booking, Pickup pickup, VehicleReturn vehicleReturn) {
        List<ExtraCharge> extras = new ArrayList<>();
        for (ChargePolicy policy : policies) {
            policy.assess(booking, pickup, vehicleReturn).ifPresent(extras::add);
        }
        if (vehicleReturn.damageAmount().signum() > 0) {
            extras.add(new ExtraCharge(ChargeType.DAMAGE, vehicleReturn.damageAmount(), vehicleReturn.notes()));
        }
        return new Bill(booking, booking.getAmount(), extras);
    }
}
