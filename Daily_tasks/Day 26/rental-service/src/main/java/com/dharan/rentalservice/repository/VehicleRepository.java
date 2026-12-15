package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.Vehicle;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class VehicleRepository {

    private final List<Vehicle> vehicles = List.of(
            new Vehicle(1, "TN01AA1000", "Maruti Swift", "Hatchback", "Chennai", new BigDecimal("1800"), true),
            new Vehicle(2, "TN01KS2370", "Hyundai i20", "Hatchback", "Chennai", new BigDecimal("2000"), true),
            new Vehicle(3, "TN01UK3740", "Honda City", "Sedan", "Chennai", new BigDecimal("2600"), true),
            new Vehicle(4, "TN38GQ1822", "Mahindra XUV300", "SUV", "Coimbatore", new BigDecimal("3000"), true),
            new Vehicle(5, "TN59HX1959", "Hyundai Creta", "SUV", "Madurai", new BigDecimal("3100"), false));

    public List<Vehicle> findAll() {
        return vehicles;
    }

    public Optional<Vehicle> findById(int id) {
        return vehicles.stream().filter(v -> v.id() == id).findFirst();
    }
}
