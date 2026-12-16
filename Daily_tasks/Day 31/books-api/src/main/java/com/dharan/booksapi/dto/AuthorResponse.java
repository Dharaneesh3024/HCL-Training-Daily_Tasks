package com.dharan.booksapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthorResponse(@Schema(example = "1") int id, @Schema(example = "George Orwell") String name) {
}
