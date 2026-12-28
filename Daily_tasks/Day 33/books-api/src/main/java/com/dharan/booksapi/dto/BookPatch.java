package com.dharan.booksapi.dto;

import com.dharan.booksapi.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookPatch(
        @Schema(description = "New title, left out to keep the current one", example = "Refactoring 2nd Edition") @Pattern(regexp = ".*\\S.*") @Size(max = 150) String title,
        @Schema(description = "New author name", example = "Kent Beck") @Pattern(regexp = ".*\\S.*") @Size(max = 100) String author,
        @Schema(description = "New ISBN", example = "9780132350884") @Pattern(regexp = ".*\\S.*") @Size(max = 20) @ValidIsbn String isbn,
        @Schema(description = "New year of publication", example = "2020") @Min(1450) @Max(2100) Integer year) {
}
