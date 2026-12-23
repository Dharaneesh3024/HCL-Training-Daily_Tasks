package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.Vehicle;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {

    boolean existsByPlateIgnoreCase(String plate);

    boolean existsByPlateIgnoreCaseAndIdNot(String plate, Integer id);

    @Query("""
            select v from Vehicle v join fetch v.branch b
            where v.active = true
              and (:category is null or lower(v.category) = lower(:category))
              and (:branch is null or lower(b.name) = lower(:branch))
            order by v.id
            """)
    List<Vehicle> searchActive(@Param("category") String category, @Param("branch") String branch);
}
