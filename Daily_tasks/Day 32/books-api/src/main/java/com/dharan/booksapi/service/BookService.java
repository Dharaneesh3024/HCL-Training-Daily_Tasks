package com.dharan.booksapi.service;

import com.dharan.booksapi.dto.BookPatch;
import com.dharan.booksapi.dto.BookRequest;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.mapper.BookMapper;
import com.dharan.booksapi.model.Book;
import com.dharan.booksapi.repository.BookRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository books;
    private final AuthorService authors;

    public BookService(BookRepository books, AuthorService authors) {
        this.books = books;
        this.authors = authors;
    }

    public List<BookResponse> search(String title, String author, Integer year) {
        return books.search(title, author, year).stream().map(BookMapper::toResponse).toList();
    }

    public List<BookResponse> byAuthor(int authorId) {
        authors.get(authorId);
        return books.findByAuthorIdOrderById(authorId).stream().map(BookMapper::toResponse).toList();
    }

    public BookResponse get(int id) {
        return BookMapper.toResponse(find(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        if (books.existsByIsbn(request.isbn())) {
            throw isbnTaken(request.isbn());
        }
        Book book = new Book(request.title(), authors.findOrCreate(request.author()), request.isbn(), request.year());
        return BookMapper.toResponse(books.save(book));
    }

    @Transactional
    public BookResponse update(int id, BookRequest request) {
        Book book = find(id);
        if (books.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw isbnTaken(request.isbn());
        }
        book.setTitle(request.title());
        book.setAuthor(authors.findOrCreate(request.author()));
        book.setIsbn(request.isbn());
        book.setPublishedYear(request.year());
        return BookMapper.toResponse(books.save(book));
    }

    @Transactional
    public BookResponse patch(int id, BookPatch patch) {
        Book book = find(id);
        if (patch.isbn() != null) {
            if (books.existsByIsbnAndIdNot(patch.isbn(), id)) {
                throw isbnTaken(patch.isbn());
            }
            book.setIsbn(patch.isbn());
        }
        if (patch.title() != null) {
            book.setTitle(patch.title());
        }
        if (patch.author() != null) {
            book.setAuthor(authors.findOrCreate(patch.author()));
        }
        if (patch.year() != null) {
            book.setPublishedYear(patch.year());
        }
        return BookMapper.toResponse(books.save(book));
    }

    @Transactional
    public void delete(int id) {
        books.delete(find(id));
    }

    private Book find(int id) {
        return books.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No book with id " + id));
    }

    private ResponseStatusException isbnTaken(String isbn) {
        return new ResponseStatusException(HttpStatus.CONFLICT, "ISBN " + isbn + " already exists");
    }
}
