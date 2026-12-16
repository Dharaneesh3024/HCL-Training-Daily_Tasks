package com.dharan.booksapi.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record BookPatch(
        @Pattern(regexp = ".*\\S.*") String title,
        @Pattern(regexp = ".*\\S.*") String author,
        @Pattern(regexp = ".*\\S.*") String isbn,
        @Min(1450) @Max(2100) Integer year) {
}
