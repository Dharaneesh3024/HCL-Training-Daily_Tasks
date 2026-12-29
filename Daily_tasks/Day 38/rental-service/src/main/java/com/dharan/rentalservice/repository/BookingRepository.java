package com.dharan.rentalservice.repository;

import com.dharan.rentalservice.model.Booking;
import com.dharan.rentalservice.model.BookingStatus;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Integer> {

    boolean existsByVehicleIdAndStatusAndStartDateLessThanAndEndDateGreaterThan(int vehicleId, BookingStatus status,
                                                                                LocalDate end, LocalDate start);

    boolean existsByIdAndVehicleIdAndCustomerId(int id, int vehicleId, int customerId);

    @Query(value = "select b from Booking b join fetch b.vehicle join fetch b.customer where b.vehicle.id = :vehicleId",
            countQuery = "select count(b) from Booking b where b.vehicle.id = :vehicleId")
    Page<Booking> findByVehicle(@Param("vehicleId") int vehicleId, Pageable pageable);

    @Query(value = "select b from Booking b join fetch b.vehicle join fetch b.customer where b.customer.id = :customerId",
            countQuery = "select count(b) from Booking b where b.customer.id = :customerId")
    Page<Booking> findByCustomer(@Param("customerId") int customerId, Pageable pageable);
}
