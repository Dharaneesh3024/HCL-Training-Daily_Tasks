package com.dharan.rentalservice.controller;

import com.dharan.rentalservice.dto.MaintenanceBlockRequest;
import com.dharan.rentalservice.dto.MaintenanceBlockResponse;
import com.dharan.rentalservice.service.MaintenanceService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/vehicles/{vehicleId}/maintenance-blocks")
public class MaintenanceController {

    private final MaintenanceService service;

    public MaintenanceController(MaintenanceService service) {
        this.service = service;
    }

    @GetMapping
    public List<MaintenanceBlockResponse> list(@PathVariable("vehicleId") int vehicleId) {
        return service.list(vehicleId);
    }

    @PostMapping
    public ResponseEntity<MaintenanceBlockResponse> create(@PathVariable("vehicleId") int vehicleId,
                                                           @Valid @RequestBody MaintenanceBlockRequest request) {
        MaintenanceBlockResponse created = service.create(vehicleId, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{blockId}")
    public ResponseEntity<Void> delete(@PathVariable("vehicleId") int vehicleId, @PathVariable("blockId") int blockId) {
        service.delete(vehicleId, blockId);
        return ResponseEntity.noContent().build();
    }
}
