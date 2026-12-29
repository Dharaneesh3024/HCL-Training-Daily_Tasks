
package com.carrental.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.carrental.exception.BranchNotFoundException;
import com.carrental.model.Branch;
import com.carrental.repository.BranchRepository;
import com.carrental.repository.CarRepository;

@Service
public class BranchService {

    private static final Logger log = LoggerFactory.getLogger(BranchService.class);

    private final BranchRepository branchRepository;
    private final CarRepository carRepository;

    public BranchService(BranchRepository branchRepository, CarRepository carRepository) {
        this.branchRepository = branchRepository;
        this.carRepository = carRepository;
    }

    public Branch addBranch(Branch branch) {
        Branch saved = branchRepository.save(branch);
        log.info("Branch created: branchId={}", saved.getId());
        return saved;
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    public Page<Branch> getAllBranches(Pageable pageable) {
        return branchRepository.findAll(pageable);
    }

    public Branch getBranchById(int id) {
        return branchRepository.findById(id)
                .orElseThrow(() ->
                    new BranchNotFoundException("Branch not found with id: " + id));
    }

    public Branch updateBranch(int id, Branch updatedBranch) {
        Branch existingBranch = getBranchById(id);

        existingBranch.setName(updatedBranch.getName());
        existingBranch.setAddress(updatedBranch.getAddress());
        existingBranch.setCity(updatedBranch.getCity());
        existingBranch.setPhone(updatedBranch.getPhone());

        Branch saved = branchRepository.save(existingBranch);
        log.info("Branch updated: branchId={}", saved.getId());
        return saved;
    }
    
  

    public void deleteBranch(int id) {
        Branch branch = getBranchById(id);
        if (carRepository.existsByBranchId(id)) {
            log.warn("Branch deletion rejected: branchId={} has assigned cars", id);
            throw new IllegalArgumentException("Branch has assigned cars and cannot be deleted");
        }
        branchRepository.delete(branch);
        log.info("Branch deleted: branchId={}", id);
    }
}
