package com.dharan.booksapi.dto;

import com.dharan.booksapi.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 150) String title,
        @NotBlank @Size(max = 100) String author,
        @NotBlank @ValidIsbn String isbn,
        @Min(1450) @Max(2100) int year) {
}
