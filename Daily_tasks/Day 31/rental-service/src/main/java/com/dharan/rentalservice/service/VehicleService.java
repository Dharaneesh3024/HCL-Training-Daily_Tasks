package com.dharan.rentalservice.service;

import io.swagger.v3.oas.annotations.media.Schema;
import com.dharan.rentalservice.config.RentalProperties;
import com.dharan.rentalservice.dto.VehiclePatch;
import com.dharan.rentalservice.dto.VehicleRequest;
import com.dharan.rentalservice.dto.VehicleResponse;
import com.dharan.rentalservice.mapper.VehicleMapper;
import com.dharan.rentalservice.model.Vehicle;
import com.dharan.rentalservice.repository.VehicleRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VehicleService {

    public record Quote(
            @Schema(example = "1") int vehicleId,
            @Schema(example = "3") int days,
            @Schema(description = "Daily rate times days", example = "5400") BigDecimal rentalAmount,
            @Schema(description = "Daily rate times the late fee factor of the active profile", example = "1800") BigDecimal lateFeePerDay) {
    }

    private final VehicleRepository repository;
    private final RentalProperties properties;

    public VehicleService(VehicleRepository repository, RentalProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    public List<VehicleResponse> list(String category, String branch) {
        return repository.findAll().stream()
                .filter(Vehicle::active)
                .filter(v -> category == null || v.category().equalsIgnoreCase(category))
                .filter(v -> branch == null || v.branch().equalsIgnoreCase(branch))
                .map(VehicleMapper::toResponse)
                .toList();
    }

    public VehicleResponse get(int id) {
        return VehicleMapper.toResponse(find(id));
    }

    public VehicleResponse create(VehicleRequest request) {
        ensurePlateFree(request.plate(), 0);
        return VehicleMapper.toResponse(repository.save(VehicleMapper.toEntity(repository.nextId(), request)));
    }

    public VehicleResponse update(int id, VehicleRequest request) {
        find(id);
        ensurePlateFree(request.plate(), id);
        return VehicleMapper.toResponse(repository.save(VehicleMapper.toEntity(id, request)));
    }

    public VehicleResponse patch(int id, VehiclePatch patch) {
        Vehicle current = find(id);
        String plate = patch.plate() != null ? patch.plate() : current.plate();
        ensurePlateFree(plate, id);
        Vehicle updated = new Vehicle(id, plate,
                patch.model() != null ? patch.model() : current.model(),
                patch.category() != null ? patch.category() : current.category(),
                patch.branch() != null ? patch.branch() : current.branch(),
                patch.dailyRate() != null ? patch.dailyRate() : current.dailyRate(),
                patch.active() != null ? patch.active() : current.active());
        return VehicleMapper.toResponse(repository.save(updated));
    }

    public void delete(int id) {
        find(id);
        repository.deleteById(id);
    }

    public Quote quote(int id, int days) {
        if (days < 1 || days > properties.maxBookingDays()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 1 to " + properties.maxBookingDays()
                    + " days or contact " + properties.supportEmail());
        }
        Vehicle vehicle = find(id);
        return new Quote(id, days, vehicle.dailyRate().multiply(BigDecimal.valueOf(days)),
                vehicle.dailyRate().multiply(BigDecimal.valueOf(properties.lateFeeFactor())));
    }

    private Vehicle find(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No vehicle with id " + id));
    }

    private void ensurePlateFree(String plate, int ownId) {
        if (repository.plateTaken(plate, ownId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Plate " + plate + " already exists");
        }
    }
}
