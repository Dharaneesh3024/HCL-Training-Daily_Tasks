package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.Vehicle;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {

    boolean existsByPlateIgnoreCase(String plate);

    boolean existsByPlateIgnoreCaseAndIdNot(String plate, Integer id);

    @Query(value = """
            select v from Vehicle v join fetch v.branch b
            where v.active = true
              and (:category is null or lower(v.category) = lower(:category))
              and (:branch is null or lower(b.name) = lower(:branch))
            """,
            countQuery = """
            select count(v) from Vehicle v join v.branch b
            where v.active = true
              and (:category is null or lower(v.category) = lower(:category))
              and (:branch is null or lower(b.name) = lower(:branch))
            """)
    Page<Vehicle> searchActive(@Param("category") String category, @Param("branch") String branch, Pageable pageable);

    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("select v from Vehicle v where v.id = :id")
    Optional<Vehicle> findForBooking(@Param("id") Integer id);
}
