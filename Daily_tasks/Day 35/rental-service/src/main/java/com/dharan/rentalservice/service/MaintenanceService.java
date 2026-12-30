package com.dharan.rentalservice.service;

import com.dharan.rentalservice.dto.MaintenanceBlockRequest;
import com.dharan.rentalservice.dto.MaintenanceBlockResponse;
import com.dharan.rentalservice.mapper.VehicleMapper;
import com.dharan.rentalservice.model.MaintenanceBlock;
import com.dharan.rentalservice.repository.MaintenanceBlockRepository;
import com.dharan.rentalservice.repository.VehicleRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MaintenanceService {

    private final MaintenanceBlockRepository repository;
    private final VehicleRepository vehicles;

    public MaintenanceService(MaintenanceBlockRepository repository, VehicleRepository vehicles) {
        this.repository = repository;
        this.vehicles = vehicles;
    }

    @Transactional(readOnly = true)
    public List<MaintenanceBlockResponse> list(int vehicleId) {
        requireVehicle(vehicleId);
        return repository.findByVehicleIdOrderByStartDate(vehicleId).stream().map(VehicleMapper::toResponse).toList();
    }

    @Transactional
    public MaintenanceBlockResponse create(int vehicleId, MaintenanceBlockRequest request) {
        requireVehicle(vehicleId);
        if (!request.endDate().isAfter(request.startDate())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "End date must be after start date");
        }
        if (repository.existsByVehicleIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(vehicleId,
                request.endDate(), request.startDate())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dates overlap an existing maintenance block");
        }
        MaintenanceBlock block = new MaintenanceBlock(vehicleId, request.startDate(), request.endDate(),
                request.reason());
        return VehicleMapper.toResponse(repository.saveAndFlush(block));
    }

    @Transactional
    public void delete(int vehicleId, int blockId) {
        requireVehicle(vehicleId);
        MaintenanceBlock block = repository.findByIdAndVehicleId(blockId, vehicleId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No maintenance block with id " + blockId));
        repository.delete(block);
    }

    private void requireVehicle(int vehicleId) {
        if (!vehicles.existsById(vehicleId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No vehicle with id " + vehicleId);
        }
    }
}
