package com.dharan.rentalservice.service;

import com.dharan.rentalservice.dto.BranchResponse;
import com.dharan.rentalservice.mapper.VehicleMapper;
import com.dharan.rentalservice.repository.BranchRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BranchService {

    private final BranchRepository repository;

    public BranchService(BranchRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> list() {
        return repository.findAllWithVehicles().stream().map(VehicleMapper::toResponse).toList();
    }
}
