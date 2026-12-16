package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.config.RentalProperties;
import com.dharan.rentalservice.dto.VehiclePatch;
import com.dharan.rentalservice.dto.VehicleRequest;
import com.dharan.rentalservice.dto.VehicleResponse;
import com.dharan.rentalservice.service.VehicleService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1")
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
    public List<VehicleResponse> list(@RequestParam(name = "category", required = false) String category,
                                      @RequestParam(name = "branch", required = false) String branch) {
        return service.list(category, branch);
    }

    @GetMapping("/vehicles/{id}")
    public VehicleResponse get(@PathVariable("id") int id) {
        return service.get(id);
    }

    @PostMapping("/vehicles")
    public ResponseEntity<VehicleResponse> create(@Valid @RequestBody VehicleRequest request) {
        VehicleResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/vehicles/{id}")
    public VehicleResponse update(@PathVariable("id") int id, @Valid @RequestBody VehicleRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/vehicles/{id}")
    public VehicleResponse patch(@PathVariable("id") int id, @Valid @RequestBody VehiclePatch patch) {
        return service.patch(id, patch);
    }

    @DeleteMapping("/vehicles/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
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
