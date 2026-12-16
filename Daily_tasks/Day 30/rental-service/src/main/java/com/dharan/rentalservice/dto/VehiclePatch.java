package com.dharan.rentalservice.dto;

import com.dharan.rentalservice.validation.ValidPlate;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record VehiclePatch(
        @Pattern(regexp = ".*\\S.*") @ValidPlate String plate,
        @Pattern(regexp = ".*\\S.*") @Size(max = 60) String model,
        @Pattern(regexp = ".*\\S.*") @Size(max = 30) String category,
        @Pattern(regexp = ".*\\S.*") @Size(max = 40) String branch,
        @DecimalMin("1") @DecimalMax("100000") BigDecimal dailyRate,
        Boolean active) {
}
