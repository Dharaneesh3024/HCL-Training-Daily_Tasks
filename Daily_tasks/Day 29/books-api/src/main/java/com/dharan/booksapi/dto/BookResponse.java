package com.dharan.booksapi.dto;

public record BookResponse(int id, String title, int authorId, String author, String isbn, int year) {
}
