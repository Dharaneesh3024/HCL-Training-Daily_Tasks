package com.dharan.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;

public record LoanResponse(
        @Schema(example = "1") int id,
        @Schema(example = "1") int memberId,
        @Schema(example = "1") int bookId,
        @Schema(example = "Nineteen Eighty-Four") String bookTitle,
        @Schema(example = "2026-12-23") LocalDate borrowedOn,
        @Schema(description = "Empty until the book is returned", example = "2026-12-30") LocalDate returnedOn) {
}
