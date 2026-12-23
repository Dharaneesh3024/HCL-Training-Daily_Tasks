package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.Branch;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, Integer> {

    Optional<Branch> findByNameIgnoreCase(String name);
}
