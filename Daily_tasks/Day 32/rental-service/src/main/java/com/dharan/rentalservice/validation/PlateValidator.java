package com.dharan.rentalservice.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class PlateValidator implements ConstraintValidator<ValidPlate, String> {

    private static final Pattern PLATE = Pattern.compile("^[A-Z]{2}[0-9]{2}[A-Z]{1,3}[0-9]{4}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || value.isBlank() || PLATE.matcher(value).matches();
    }
}
