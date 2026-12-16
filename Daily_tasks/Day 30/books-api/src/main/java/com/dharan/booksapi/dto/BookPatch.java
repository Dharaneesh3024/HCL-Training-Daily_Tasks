package com.dharan.booksapi.dto;

import com.dharan.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookPatch(
        @Pattern(regexp = ".*\\S.*") @Size(max = 150) String title,
        @Pattern(regexp = ".*\\S.*") @Size(max = 100) String author,
        @Pattern(regexp = ".*\\S.*") @ValidIsbn String isbn,
        @Min(1450) @Max(2100) Integer year) {
}
