package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.MaintenanceBlock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceBlockRepository extends JpaRepository<MaintenanceBlock, Integer> {

    List<MaintenanceBlock> findByVehicleIdOrderByStartDate(int vehicleId);

    Optional<MaintenanceBlock> findByIdAndVehicleId(Integer id, int vehicleId);

    boolean existsByVehicleIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(int vehicleId, LocalDate endDate,
                                                                                  LocalDate startDate);
}
