package com.dharan.rentalservice.service;

import io.swagger.v3.oas.annotations.media.Schema;
import com.dharan.rentalservice.config.RentalProperties;
import com.dharan.rentalservice.dto.PageResponse;
import com.dharan.rentalservice.dto.VehiclePatch;
import com.dharan.rentalservice.dto.VehicleRequest;
import com.dharan.rentalservice.dto.VehicleResponse;
import com.dharan.rentalservice.mapper.VehicleMapper;
import com.dharan.rentalservice.model.Branch;
import com.dharan.rentalservice.model.Vehicle;
import com.dharan.rentalservice.repository.BranchRepository;
import com.dharan.rentalservice.repository.VehicleRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VehicleService {

    public record Quote(
            @Schema(example = "1") int vehicleId,
            @Schema(example = "3") int days,
            @Schema(description = "Daily rate times days", example = "5400") BigDecimal rentalAmount,
            @Schema(description = "Daily rate times the late fee factor of the active profile", example = "1800") BigDecimal lateFeePerDay) {
    }

    private static final Map<String, String> SORT_FIELDS = Map.of("id", "id", "model", "model",
            "category", "category", "dailyRate", "dailyRate", "branch", "branch.name");

    private final VehicleRepository repository;
    private final BranchRepository branches;
    private final RentalProperties properties;

    public VehicleService(VehicleRepository repository, BranchRepository branches, RentalProperties properties) {
        this.repository = repository;
        this.branches = branches;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public PageResponse<VehicleResponse> list(String category, String branch, int page, int size, String sortBy,
                                              String dir) {
        PageRequest request = Paging.of(page, size, sortBy, dir, SORT_FIELDS);
        return PageResponse.of(repository.searchActive(category, branch, request).map(VehicleMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public VehicleResponse get(int id) {
        return VehicleMapper.toResponse(find(id));
    }

    @Transactional
    public VehicleResponse create(VehicleRequest request) {
        if (repository.existsByPlateIgnoreCase(request.plate())) {
            throw plateTaken(request.plate());
        }
        Vehicle vehicle = new Vehicle(request.plate(), request.model(), request.category(),
                branch(request.branch()), request.dailyRate(), request.active());
        return VehicleMapper.toResponse(repository.saveAndFlush(vehicle));
    }

    @Transactional
    public VehicleResponse update(int id, VehicleRequest request) {
        Vehicle vehicle = find(id);
        ensurePlateFree(request.plate(), id);
        vehicle.setPlate(request.plate());
        vehicle.setModel(request.model());
        vehicle.setCategory(request.category());
        vehicle.setBranch(branch(request.branch()));
        vehicle.setDailyRate(request.dailyRate());
        vehicle.setActive(request.active());
        return VehicleMapper.toResponse(repository.saveAndFlush(vehicle));
    }

    @Transactional
    public VehicleResponse patch(int id, VehiclePatch patch) {
        Vehicle vehicle = find(id);
        if (patch.plate() != null) {
            ensurePlateFree(patch.plate(), id);
            vehicle.setPlate(patch.plate());
        }
        if (patch.model() != null) {
            vehicle.setModel(patch.model());
        }
        if (patch.category() != null) {
            vehicle.setCategory(patch.category());
        }
        if (patch.branch() != null) {
            vehicle.setBranch(branch(patch.branch()));
        }
        if (patch.dailyRate() != null) {
            vehicle.setDailyRate(patch.dailyRate());
        }
        if (patch.active() != null) {
            vehicle.setActive(patch.active());
        }
        return VehicleMapper.toResponse(repository.saveAndFlush(vehicle));
    }

    @Transactional
    public void delete(int id) {
        repository.delete(find(id));
        repository.flush();
    }

    @Transactional(readOnly = true)
    public Quote quote(int id, int days) {
        if (days < 1 || days > properties.maxBookingDays()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose 1 to " + properties.maxBookingDays()
                    + " days or contact " + properties.supportEmail());
        }
        Vehicle vehicle = find(id);
        BigDecimal rentalAmount = vehicle.getDailyRate()
                .multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal lateFeePerDay = vehicle.getDailyRate()
                .multiply(BigDecimal.valueOf(properties.lateFeeFactor()))
                .setScale(2, RoundingMode.HALF_UP);
        return new Quote(id, days, rentalAmount, lateFeePerDay);
    }

    private Vehicle find(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No vehicle with id " + id));
    }

    private Branch branch(String name) {
        return branches.findByNameIgnoreCase(name).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "No branch named " + name));
    }

    private void ensurePlateFree(String plate, int ownId) {
        if (repository.existsByPlateIgnoreCaseAndIdNot(plate, ownId)) {
            throw plateTaken(plate);
        }
    }

    private static ResponseStatusException plateTaken(String plate) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Plate " + plate + " already exists");
    }
}
