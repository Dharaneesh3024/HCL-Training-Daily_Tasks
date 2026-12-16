package com.dharan.rentalservice.config;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "rental")
public record RentalProperties(
        @Min(1) @Max(90) int maxBookingDays,
        @DecimalMin("1.0") double lateFeeFactor,
        @NotBlank @Email String supportEmail) {
}
