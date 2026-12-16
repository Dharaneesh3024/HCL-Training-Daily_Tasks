package com.dharan.booksapi.mapper;

import com.dharan.booksapi.dto.AuthorResponse;
import com.dharan.booksapi.dto.BookRequest;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.model.Author;
import com.dharan.booksapi.model.Book;

public final class BookMapper {

    private BookMapper() {
    }

    public static Book toEntity(int id, int authorId, BookRequest request) {
        return new Book(id, request.title(), authorId, request.isbn(), request.year());
    }

    public static BookResponse toResponse(Book book, Author author) {
        return new BookResponse(book.id(), book.title(), author.id(), author.name(), book.isbn(), book.year());
    }

    public static AuthorResponse toResponse(Author author) {
        return new AuthorResponse(author.id(), author.name());
    }
}
