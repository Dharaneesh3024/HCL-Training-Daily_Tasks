package com.carrental.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    private Customer customer;

    @ManyToOne
    private Car car;

    private LocalDate startDate;
    private LocalDate endDate;
    private Double baseAmount = 0.0;
    private Double lateFee = 0.0;
    private Double fuelCharge = 0.0;
    private Double damageCharge = 0.0;
    private double extraCharges;
    private double totalAmount;
    private String status = "ACTIVE";

    private Integer pickupOdometer;
    private Double pickupFuelLevel;
    private String pickupNotes;
    private String pickupInspectedBy;
    private LocalDateTime pickupInspectedAt;

    private Integer returnOdometer;
    private Double returnFuelLevel;
    private LocalDate actualReturnDate;
    private String returnCondition;
    private String inspectionNotes;
    private Boolean damageReported = false;
    private String damageDescription;
    private String returnInspectedBy;
    private LocalDateTime returnInspectedAt;

    public Rental() {
    }

    public Rental(Customer customer, Car car, LocalDate startDate, LocalDate endDate,
                  double totalAmount, String status) {
        super();
        this.customer = customer;
        this.car = car;
        this.startDate = startDate;
        this.endDate = endDate;
        this.baseAmount = totalAmount;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) {
        this.car = car;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getBaseAmount() {
        return baseAmount != null ? baseAmount : 0.0;
    }

    public void setBaseAmount(double baseAmount) {
        this.baseAmount = baseAmount;
    }

    public double getLateFee() {
        return lateFee != null ? lateFee : 0.0;
    }

    public void setLateFee(double lateFee) {
        this.lateFee = lateFee;
    }

    public double getFuelCharge() {
        return fuelCharge != null ? fuelCharge : 0.0;
    }

    public void setFuelCharge(double fuelCharge) {
        this.fuelCharge = fuelCharge;
    }

    public double getDamageCharge() {
        return damageCharge != null ? damageCharge : 0.0;
    }

    public void setDamageCharge(double damageCharge) {
        this.damageCharge = damageCharge;
    }

    public double getExtraCharges() {
        return extraCharges;
    }

    public void setExtraCharges(double extraCharges) {
        this.extraCharges = extraCharges;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getFinalAmount() {
        double base = getBaseAmount() > 0 ? getBaseAmount() : totalAmount;
        return Math.round((base + extraCharges) * 100.0) / 100.0;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getPickupOdometer() {
        return pickupOdometer;
    }

    public void setPickupOdometer(Integer pickupOdometer) {
        this.pickupOdometer = pickupOdometer;
    }

    public Double getPickupFuelLevel() {
        return pickupFuelLevel;
    }

    public void setPickupFuelLevel(Double pickupFuelLevel) {
        this.pickupFuelLevel = pickupFuelLevel;
    }

    public String getPickupNotes() {
        return pickupNotes;
    }

    public void setPickupNotes(String pickupNotes) {
        this.pickupNotes = pickupNotes;
    }

    public String getPickupInspectedBy() {
        return pickupInspectedBy;
    }

    public void setPickupInspectedBy(String pickupInspectedBy) {
        this.pickupInspectedBy = pickupInspectedBy;
    }

    public LocalDateTime getPickupInspectedAt() {
        return pickupInspectedAt;
    }

    public void setPickupInspectedAt(LocalDateTime pickupInspectedAt) {
        this.pickupInspectedAt = pickupInspectedAt;
    }

    public Integer getReturnOdometer() {
        return returnOdometer;
    }

    public void setReturnOdometer(Integer returnOdometer) {
        this.returnOdometer = returnOdometer;
    }

    public Double getReturnFuelLevel() {
        return returnFuelLevel;
    }

    public void setReturnFuelLevel(Double returnFuelLevel) {
        this.returnFuelLevel = returnFuelLevel;
    }

    public LocalDate getActualReturnDate() {
        return actualReturnDate;
    }

    public void setActualReturnDate(LocalDate actualReturnDate) {
        this.actualReturnDate = actualReturnDate;
    }

    public String getReturnCondition() {
        return returnCondition;
    }

    public void setReturnCondition(String returnCondition) {
        this.returnCondition = returnCondition;
    }

    public String getInspectionNotes() {
        return inspectionNotes;
    }

    public void setInspectionNotes(String inspectionNotes) {
        this.inspectionNotes = inspectionNotes;
    }

    public boolean isDamageReported() {
        return Boolean.TRUE.equals(damageReported);
    }

    public void setDamageReported(boolean damageReported) {
        this.damageReported = damageReported;
    }

    public String getDamageDescription() {
        return damageDescription;
    }

    public void setDamageDescription(String damageDescription) {
        this.damageDescription = damageDescription;
    }

    public String getReturnInspectedBy() {
        return returnInspectedBy;
    }

    public void setReturnInspectedBy(String returnInspectedBy) {
        this.returnInspectedBy = returnInspectedBy;
    }

    public LocalDateTime getReturnInspectedAt() {
        return returnInspectedAt;
    }

    public void setReturnInspectedAt(LocalDateTime returnInspectedAt) {
        this.returnInspectedAt = returnInspectedAt;
    }

    @Override
    public String toString() {
        return "Rental [id=" + id + ", customer=" + customer + ", car=" + car
                + ", totalAmount=" + totalAmount + ", status=" + status + "]";
    }
}
