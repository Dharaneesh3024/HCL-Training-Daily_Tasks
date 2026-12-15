package com.carrental.controller;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.carrental.dto.MaintenanceRequest;
import com.carrental.model.Maintenance;
import com.carrental.service.MaintenanceService;
import com.carrental.util.PaginationUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;
    

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @PostMapping
    public Maintenance scheduleMaintenance(
            @Valid @RequestBody MaintenanceRequest request) {
        return maintenanceService.scheduleMaintenance(request);
    }
    
    @GetMapping()
    public List<Maintenance> getAllMaintenance(){
    	return maintenanceService.getAllMaintenance();
    }

    @GetMapping("/paged")
    public ResponseEntity<Page<Maintenance>> getMaintenancePaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(maintenanceService.getAllMaintenance(
                PaginationUtils.createPageable(
                        page, size, sortBy, direction,
                        Set.of("id", "startDate", "endDate"))));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Maintenance> getMaintenance(@PathVariable int id){
    	Maintenance requestedMaintenance=maintenanceService.getMaintenance(id);
    	return ResponseEntity.ok(requestedMaintenance);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeMaintenance(@PathVariable int id){
    	maintenanceService.removeMaintenance(id);
    	return ResponseEntity.status(HttpStatus.NO_CONTENT).build(); 
    	}
    
    @PutMapping("/{id}")
    public ResponseEntity<Maintenance> updateMaintenance(@PathVariable int id,@Valid @RequestBody MaintenanceRequest request){
    	Maintenance maintenance=maintenanceService.updateMaintenance(id, request);
    	return ResponseEntity.ok(maintenance);
    }
}