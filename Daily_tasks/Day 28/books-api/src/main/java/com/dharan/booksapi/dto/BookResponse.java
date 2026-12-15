package com.dharan.booksapi.dto;

public record BookResponse(int id, String title, String author, String isbn, int year) {
}
