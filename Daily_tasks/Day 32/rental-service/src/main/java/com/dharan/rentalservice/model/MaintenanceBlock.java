package com.dharan.rentalservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "maintenance_block")
public class MaintenanceBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "block_id")
    private Integer id;

    @Column(name = "vehicle_id", nullable = false)
    private int vehicleId;

    @Column(name = "from_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "to_date", nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, length = 100)
    private String reason;

    protected MaintenanceBlock() {
    }

    public MaintenanceBlock(int vehicleId, LocalDate startDate, LocalDate endDate, String reason) {
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
    }

    public Integer getId() {
        return id;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public String getReason() {
        return reason;
    }
}
