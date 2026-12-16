package com.dharan.rentalservice.service;

import com.dharan.rentalservice.dto.MaintenanceBlockRequest;
import com.dharan.rentalservice.dto.MaintenanceBlockResponse;
import com.dharan.rentalservice.model.MaintenanceBlock;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MaintenanceService {

    private final Map<Integer, MaintenanceBlock> blocks = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);
    private final VehicleService vehicles;

    public MaintenanceService(VehicleService vehicles) {
        this.vehicles = vehicles;
    }

    public List<MaintenanceBlockResponse> list(int vehicleId) {
        vehicles.get(vehicleId);
        return blocks.values().stream()
                .filter(b -> b.vehicleId() == vehicleId)
                .sorted(Comparator.comparing(MaintenanceBlock::startDate))
                .map(MaintenanceService::toResponse)
                .toList();
    }

    public MaintenanceBlockResponse create(int vehicleId, MaintenanceBlockRequest request) {
        vehicles.get(vehicleId);
        if (request.endDate().isBefore(request.startDate())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "End date is before start date");
        }
        boolean overlaps = blocks.values().stream()
                .filter(b -> b.vehicleId() == vehicleId)
                .anyMatch(b -> !b.startDate().isAfter(request.endDate()) && !request.startDate().isAfter(b.endDate()));
        if (overlaps) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Dates overlap an existing maintenance block");
        }
        MaintenanceBlock block = new MaintenanceBlock(nextId.getAndIncrement(), vehicleId, request.startDate(),
                request.endDate(), request.reason());
        blocks.put(block.id(), block);
        return toResponse(block);
    }

    public void delete(int vehicleId, int blockId) {
        vehicles.get(vehicleId);
        MaintenanceBlock block = blocks.get(blockId);
        if (block == null || block.vehicleId() != vehicleId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No maintenance block with id " + blockId);
        }
        blocks.remove(blockId);
    }

    private static MaintenanceBlockResponse toResponse(MaintenanceBlock b) {
        return new MaintenanceBlockResponse(b.id(), b.vehicleId(), b.startDate(), b.endDate(), b.reason());
    }
}
