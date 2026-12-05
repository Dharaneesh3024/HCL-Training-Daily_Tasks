package com.carrental.model;

import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class RentalReturnRequest {

    @PositiveOrZero(message = "Extra charges cannot be negative")
    private double extraCharges;

    @NotBlank(message = "Return condition cannot be blank")
    private String returnCondition;

    @Size(max = 500, message = "Inspection notes cannot exceed 500 characters")
    private String inspectionNotes;

    @PositiveOrZero(message = "Return odometer cannot be negative")
    private Integer returnOdometer;

    @DecimalMin(value = "0.0", message = "Return fuel level cannot be below 0")
    @DecimalMax(value = "100.0", message = "Return fuel level cannot exceed 100")
    private Double returnFuelLevel;

    private LocalDate actualReturnDate;

    private boolean damageReported;

    @Size(max = 500, message = "Damage description cannot exceed 500 characters")
    private String damageDescription;

    @PositiveOrZero(message = "Damage charge cannot be negative")
    private double damageCharge;

    public double getExtraCharges() {
        return extraCharges;
    }

    public void setExtraCharges(double extraCharges) {
        this.extraCharges = extraCharges;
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

    public boolean isDamageReported() {
        return damageReported;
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

    public double getDamageCharge() {
        return damageCharge;
    }

    public void setDamageCharge(double damageCharge) {
        this.damageCharge = damageCharge;
    }
}
