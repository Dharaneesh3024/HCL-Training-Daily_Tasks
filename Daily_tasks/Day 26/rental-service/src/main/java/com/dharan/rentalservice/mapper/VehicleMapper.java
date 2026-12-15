package com.dharan.rentalservice.mapper;

import com.dharan.rentalservice.dto.VehicleRequest;
import com.dharan.rentalservice.dto.VehicleResponse;
import com.dharan.rentalservice.model.Vehicle;

public final class VehicleMapper {

    private VehicleMapper() {
    }

    public static Vehicle toEntity(int id, VehicleRequest request) {
        return new Vehicle(id, request.plate(), request.model(), request.category(), request.branch(),
                request.dailyRate(), request.active());
    }

    public static VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(vehicle.id(), vehicle.plate(), vehicle.model(), vehicle.category(),
                vehicle.branch(), vehicle.dailyRate(), vehicle.active());
    }
}
