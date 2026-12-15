package com.dharan.rentalservice.service;

import com.dharan.rentalservice.config.RentalProperties;
import com.dharan.rentalservice.model.Vehicle;
import com.dharan.rentalservice.repository.VehicleRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VehicleService {

    public record Quote(int vehicleId, int days, BigDecimal rentalAmount, BigDecimal lateFeePerDay) {
    }

    private final VehicleRepository repository;
    private final RentalProperties properties;

    public VehicleService(VehicleRepository repository, RentalProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    public List<Vehicle> listVehicles() {
        return repository.findAll().stream().filter(Vehicle::active).toList();
    }

    public Vehicle getVehicle(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No vehicle with id " + id));
    }

    public Quote quote(int id, int days) {
        if (days < 1 || days > properties.maxBookingDays()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 1 to " + properties.maxBookingDays()
                    + " days or contact " + properties.supportEmail());
        }
        Vehicle vehicle = getVehicle(id);
        return new Quote(id, days, vehicle.dailyRate().multiply(BigDecimal.valueOf(days)),
                vehicle.dailyRate().multiply(BigDecimal.valueOf(properties.lateFeeFactor())));
    }
}
