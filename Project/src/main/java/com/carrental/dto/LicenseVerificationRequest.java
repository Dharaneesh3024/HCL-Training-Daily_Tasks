package com.carrental.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LicenseVerificationRequest {

    @NotBlank(message = "Verification status is required (VERIFIED or REJECTED)")
    private String status;

    @Size(max = 500, message = "Verification notes cannot exceed 500 characters")
    private String notes;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
