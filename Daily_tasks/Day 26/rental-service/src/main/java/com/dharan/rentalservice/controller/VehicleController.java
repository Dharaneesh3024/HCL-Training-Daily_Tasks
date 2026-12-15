package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.config.RentalProperties;
import com.dharan.rentalservice.model.Vehicle;
import com.dharan.rentalservice.service.VehicleService;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class VehicleController {

    private final VehicleService service;
    private final RentalProperties properties;
    private final Environment environment;

    public VehicleController(VehicleService service, RentalProperties properties, Environment environment) {
        this.service = service;
        this.properties = properties;
        this.environment = environment;
    }

    @GetMapping("/vehicles")
    public List<Vehicle> list() {
        return service.listVehicles();
    }

    @GetMapping("/vehicles/{id}")
    public Vehicle get(@PathVariable("id") int id) {
        return service.getVehicle(id);
    }

    @GetMapping("/vehicles/{id}/quote")
    public VehicleService.Quote quote(@PathVariable("id") int id, @RequestParam("days") int days) {
        return service.quote(id, days);
    }

    @GetMapping("/settings")
    public Map<String, Object> settings() {
        return Map.of("activeProfiles", Arrays.asList(environment.getActiveProfiles()), "rental", properties);
    }
}
