package com.dharan.rentalservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import com.dharan.rentalservice.validation.ValidPlate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record VehiclePatch(
        @Schema(description = "New plate", example = "TN09ZZ0002") @Pattern(regexp = ".*\\S.*") @ValidPlate String plate,
        @Schema(description = "New model", example = "Tata Punch") @Pattern(regexp = ".*\\S.*") @Size(max = 50) String model,
        @Schema(description = "New category", example = "SUV") @Pattern(regexp = ".*\\S.*") @Size(max = 30) String category,
        @Schema(description = "New branch", example = "Madurai Anna Nagar") @Pattern(regexp = ".*\\S.*") @Size(max = 60) String branch,
        @Schema(description = "New daily rate", example = "3100") @DecimalMin("1") @DecimalMax("100000") @Digits(integer = 6, fraction = 2) BigDecimal dailyRate,
        @Schema(description = "Show or hide the vehicle", example = "false") Boolean active) {
}
