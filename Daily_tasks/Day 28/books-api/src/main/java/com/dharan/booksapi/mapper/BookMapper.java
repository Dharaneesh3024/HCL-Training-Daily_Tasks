package com.dharan.booksapi.mapper;

import com.dharan.booksapi.dto.BookRequest;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.model.Book;

public final class BookMapper {

    private BookMapper() {
    }

    public static Book toEntity(int id, BookRequest request) {
        return new Book(id, request.title(), request.author(), request.isbn(), request.year());
    }

    public static BookResponse toResponse(Book book) {
        return new BookResponse(book.id(), book.title(), book.author(), book.isbn(), book.year());
    }
}
