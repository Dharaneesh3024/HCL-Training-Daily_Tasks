package com.dharan.booksapi.mapper;

import com.dharan.booksapi.dto.AuthorResponse;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.dto.LoanResponse;
import com.dharan.booksapi.model.Author;
import com.dharan.booksapi.model.Book;
import com.dharan.booksapi.model.Loan;

public final class BookMapper {

    private BookMapper() {
    }

    public static BookResponse toResponse(Book book) {
        Author author = book.getAuthor();
        return new BookResponse(book.getId(), book.getTitle(), author.getId(), author.getName(), book.getIsbn(),
                book.getPublishedYear(), book.getCopiesAvailable());
    }

    public static AuthorResponse toAuthorResponse(Author author) {
        return new AuthorResponse(author.getId(), author.getName(), author.getBooks().size());
    }

    public static LoanResponse toLoanResponse(Loan loan) {
        return new LoanResponse(loan.getId(), loan.getMember().getId(), loan.getBook().getId(),
                loan.getBook().getTitle(), loan.getBorrowedOn(), loan.getReturnedOn());
    }
}
