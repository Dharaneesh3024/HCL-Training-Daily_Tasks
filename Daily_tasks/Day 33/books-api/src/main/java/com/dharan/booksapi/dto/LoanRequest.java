package com.dharan.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record LoanRequest(@Schema(description = "Book to borrow", example = "1") @NotNull Integer bookId) {
}
