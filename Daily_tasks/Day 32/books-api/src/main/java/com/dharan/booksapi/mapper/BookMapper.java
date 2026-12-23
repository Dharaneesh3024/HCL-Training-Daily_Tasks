package com.dharan.booksapi.mapper;

import com.dharan.booksapi.dto.AuthorResponse;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.model.Author;
import com.dharan.booksapi.model.Book;

public final class BookMapper {

    private BookMapper() {
    }

    public static BookResponse toResponse(Book book) {
        Author author = book.getAuthor();
        return new BookResponse(book.getId(), book.getTitle(), author.getId(), author.getName(), book.getIsbn(),
                book.getPublishedYear());
    }

    public static AuthorResponse toAuthorResponse(Author author) {
        return new AuthorResponse(author.getId(), author.getName());
    }
}
