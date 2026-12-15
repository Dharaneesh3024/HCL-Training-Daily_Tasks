package com.dharan.booksapi.service;

import com.dharan.booksapi.dto.BookRequest;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.mapper.BookMapper;
import com.dharan.booksapi.model.Book;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public final class BookService {

    private final Map<Integer, Book> books = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public BookService() {
        create(new BookRequest("Nineteen Eighty-Four", "George Orwell", "9780451524935", 1949));
        create(new BookRequest("Animal Farm", "George Orwell", "9780451526342", 1945));
        create(new BookRequest("Clean Code", "Robert C. Martin", "9780132350884", 2008));
    }

    public List<BookResponse> search(String title, String author, Integer year) {
        return books.values().stream()
                .filter(b -> title == null || b.title().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || b.author().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> year == null || b.year() == year)
                .sorted(Comparator.comparingInt(Book::id))
                .map(BookMapper::toResponse)
                .toList();
    }

    public BookResponse get(int id) {
        return BookMapper.toResponse(find(id));
    }

    public BookResponse create(BookRequest request) {
        ensureIsbnFree(request.isbn(), 0);
        Book book = BookMapper.toEntity(nextId.getAndIncrement(), request);
        books.put(book.id(), book);
        return BookMapper.toResponse(book);
    }

    public BookResponse update(int id, BookRequest request) {
        find(id);
        ensureIsbnFree(request.isbn(), id);
        Book book = BookMapper.toEntity(id, request);
        books.put(id, book);
        return BookMapper.toResponse(book);
    }

    public void delete(int id) {
        find(id);
        books.remove(id);
    }

    private Book find(int id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No book with id " + id);
        }
        return book;
    }

    private void ensureIsbnFree(String isbn, int ownId) {
        boolean taken = books.values().stream().anyMatch(b -> b.isbn().equals(isbn) && b.id() != ownId);
        if (taken) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN " + isbn + " already exists");
        }
    }
}
