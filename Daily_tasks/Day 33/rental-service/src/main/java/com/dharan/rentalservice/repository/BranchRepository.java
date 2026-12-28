package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.Branch;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BranchRepository extends JpaRepository<Branch, Integer> {

    Optional<Branch> findByNameIgnoreCase(String name);

    @Query("select distinct b from Branch b left join fetch b.vehicles order by b.id")
    List<Branch> findAllWithVehicles();
}
