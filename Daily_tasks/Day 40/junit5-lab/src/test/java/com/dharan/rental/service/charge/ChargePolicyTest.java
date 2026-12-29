package com.dharan.rental.service.charge;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dharan.rental.model.Booking;
import com.dharan.rental.model.Branch;
import com.dharan.rental.model.ChargeType;
import com.dharan.rental.model.Customer;
import com.dharan.rental.model.ExtraCharge;
import com.dharan.rental.model.Pickup;
import com.dharan.rental.model.Sedan;
import com.dharan.rental.model.Vehicle;
import com.dharan.rental.model.VehicleReturn;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("ChargePolicy strategies")
class ChargePolicyTest {

    private Booking booking;
    private Pickup pickup;
    private LocalDate start;
    private LocalDate end;

    @BeforeEach
    void setUp() {
        Branch branch = new Branch(1, "Chennai Central", "Chennai");
        Customer customer = new Customer(1, "Arun", "9876543210");
        Vehicle sedan = new Sedan(1, branch, "TN01AB1234", "Honda City", new BigDecimal("2000"));
        start = LocalDate.of(2026, 6, 1);
        end = LocalDate.of(2026, 6, 4);
        booking = new Booking(1, customer, sedan, start, end, new BigDecimal("6000"));
        pickup = new Pickup(1, "Staff", start, 10000, 80);
    }

    @ParameterizedTest(name = "return odometer {0} km -> charge {1}")
    @CsvSource({
            "10599, 0",
            "10600, 0",
            "10601, 8.00",
            "10750, 1200.00"
    })
    @DisplayName("ExcessKmPolicy charges Rs 8 per km beyond 200 km/day allowance")
    void excessKmPolicyBoundaries(int returnOdometer, BigDecimal expectedCharge) {
        ChargePolicy policy = new ExcessKmPolicy();
        VehicleReturn returned = new VehicleReturn(1, "Staff", end, returnOdometer, 80, "", BigDecimal.ZERO);

        Optional<ExtraCharge> result = policy.assess(booking, pickup, returned);

        if (expectedCharge.compareTo(BigDecimal.ZERO) == 0) {
            assertTrue(result.isEmpty());
        } else {
            ExtraCharge charge = result.orElseThrow();
            assertAll(
                    () -> assertEquals(ChargeType.EXCESS_KM, charge.type()),
                    () -> assertEquals(expectedCharge, charge.amount()));
        }
    }

    @ParameterizedTest(name = "return fuel {0}% -> charge {1}")
    @CsvSource({
            "100, 0",
            "80,  0",
            "79,  10.00",
            "50,  300.00"
    })
    @DisplayName("FuelPolicy charges Rs 10 per missing percent relative to pickup")
    void fuelPolicyBoundaries(int returnFuel, BigDecimal expectedCharge) {
        ChargePolicy policy = new FuelPolicy();
        VehicleReturn returned = new VehicleReturn(1, "Staff", end, 10200, returnFuel, "", BigDecimal.ZERO);

        Optional<ExtraCharge> result = policy.assess(booking, pickup, returned);

        if (expectedCharge.compareTo(BigDecimal.ZERO) == 0) {
            assertTrue(result.isEmpty());
        } else {
            ExtraCharge charge = result.orElseThrow();
            assertAll(
                    () -> assertEquals(ChargeType.FUEL, charge.type()),
                    () -> assertEquals(expectedCharge, charge.amount()));
        }
    }

    @Test
    @DisplayName("LateFeePolicy returns empty when on time or early")
    void lateFeeEmptyWhenNotLate() {
        ChargePolicy policy = new LateFeePolicy();
        VehicleReturn early = new VehicleReturn(1, "Staff", end.minusDays(1), 10200, 80, "", BigDecimal.ZERO);
        VehicleReturn onTime = new VehicleReturn(1, "Staff", end, 10200, 80, "", BigDecimal.ZERO);

        assertAll(
                () -> assertTrue(policy.assess(booking, pickup, early).isEmpty()),
                () -> assertTrue(policy.assess(booking, pickup, onTime).isEmpty()));
    }

    @ParameterizedTest(name = "{0} day(s) late -> Rs {1}")
    @CsvSource({
            "1, 3000.00",
            "2, 6000.00",
            "4, 12000.00"
    })
    @DisplayName("LateFeePolicy charges 1.5x daily rate per late day")
    void lateFeeChargesWhenLate(int lateDays, BigDecimal expectedCharge) {
        ChargePolicy policy = new LateFeePolicy();
        VehicleReturn late = new VehicleReturn(1, "Staff", end.plusDays(lateDays), 10200, 80, "", BigDecimal.ZERO);

        ExtraCharge charge = policy.assess(booking, pickup, late).orElseThrow();

        assertAll(
                () -> assertEquals(ChargeType.LATE_FEE, charge.type()),
                () -> assertEquals(expectedCharge, charge.amount()),
                () -> assertEquals(lateDays + " day(s) late", charge.reason()));
    }
}
