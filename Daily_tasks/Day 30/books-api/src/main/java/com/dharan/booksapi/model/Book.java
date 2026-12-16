package com.dharan.booksapi.model;

public record Book(int id, String title, int authorId, String isbn, int year) {
}
