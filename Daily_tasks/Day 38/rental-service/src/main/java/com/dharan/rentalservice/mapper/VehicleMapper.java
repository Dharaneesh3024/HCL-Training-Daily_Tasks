package com.dharan.rentalservice.mapper;

import com.dharan.rentalservice.dto.BookingResponse;
import com.dharan.rentalservice.dto.BranchResponse;
import com.dharan.rentalservice.dto.MaintenanceBlockResponse;
import com.dharan.rentalservice.dto.VehicleResponse;
import com.dharan.rentalservice.model.Booking;
import com.dharan.rentalservice.model.Branch;
import com.dharan.rentalservice.model.MaintenanceBlock;
import com.dharan.rentalservice.model.Vehicle;

public final class VehicleMapper {

    private VehicleMapper() {
    }

    public static VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(vehicle.getId(), vehicle.getPlate(), vehicle.getModel(), vehicle.getCategory(),
                vehicle.getBranch().getName(), vehicle.getDailyRate(), vehicle.isActive());
    }

    public static MaintenanceBlockResponse toResponse(MaintenanceBlock block) {
        return new MaintenanceBlockResponse(block.getId(), block.getVehicleId(), block.getStartDate(),
                block.getEndDate(), block.getReason());
    }

    public static BookingResponse toResponse(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getVehicle().getId(), booking.getCustomer().getId(),
                booking.getStartDate(), booking.getEndDate(), booking.getStatus().name(), booking.getRentalAmount());
    }

    public static BranchResponse toResponse(Branch branch) {
        return new BranchResponse(branch.getId(), branch.getName(), branch.getCity(), branch.getVehicles().size());
    }
}
