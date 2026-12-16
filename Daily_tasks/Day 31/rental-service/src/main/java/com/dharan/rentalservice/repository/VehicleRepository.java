package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.Vehicle;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Repository;

@Repository
public class VehicleRepository {

    private final Map<Integer, Vehicle> store = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public VehicleRepository() {
        add("TN01AA1000", "Maruti Swift", "Hatchback", "Chennai", "1800", true);
        add("TN01KS2370", "Hyundai i20", "Hatchback", "Chennai", "2000", true);
        add("TN01UK3740", "Honda City", "Sedan", "Chennai", "2600", true);
        add("TN38GQ1822", "Mahindra XUV300", "SUV", "Coimbatore", "3000", true);
        add("TN59HX1959", "Hyundai Creta", "SUV", "Madurai", "3100", false);
    }

    private void add(String plate, String model, String category, String branch, String rate, boolean active) {
        int id = nextId.getAndIncrement();
        store.put(id, new Vehicle(id, plate, model, category, branch, new BigDecimal(rate), active));
    }

    public List<Vehicle> findAll() {
        return store.values().stream().sorted(Comparator.comparingInt(Vehicle::id)).toList();
    }

    public Optional<Vehicle> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean plateTaken(String plate, int ownId) {
        return store.values().stream().anyMatch(v -> v.plate().equalsIgnoreCase(plate) && v.id() != ownId);
    }

    public int nextId() {
        return nextId.getAndIncrement();
    }

    public Vehicle save(Vehicle vehicle) {
        store.put(vehicle.id(), vehicle);
        return vehicle;
    }

    public void deleteById(int id) {
        store.remove(id);
    }
}
