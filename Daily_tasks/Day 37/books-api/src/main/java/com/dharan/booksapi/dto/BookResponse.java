package com.dharan.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record BookResponse(
        @Schema(example = "4") int id,
        @Schema(example = "Refactoring") String title,
        @Schema(example = "3") int authorId,
        @Schema(example = "Martin Fowler") String author,
        @Schema(example = "9780134757599") String isbn,
        @Schema(example = "2018") int year,
        @Schema(description = "Copies that can still be borrowed", example = "3") int copiesAvailable) {
}
