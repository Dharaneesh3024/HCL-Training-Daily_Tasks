package com.dharan.booksapi.dto;

import com.dharan.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @Schema(description = "Book title", example = "Refactoring") @NotBlank @Size(max = 150) String title,
        @Schema(description = "Author name, created if new", example = "Martin Fowler") @NotBlank @Size(max = 100) String author,
        @Schema(description = "ISBN-10 or ISBN-13, hyphens allowed", example = "9780134757599") @NotBlank @Size(max = 20) @ValidIsbn String isbn,
        @Schema(description = "Year of publication", example = "2018") @Min(1450) @Max(2100) int year) {
}
