package com.dharan.booksapi.controller;

import com.dharan.booksapi.dto.AuthorResponse;
import com.dharan.booksapi.dto.BookResponse;
import com.dharan.booksapi.mapper.BookMapper;
import com.dharan.booksapi.service.AuthorService;
import com.dharan.booksapi.service.BookService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/authors",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class AuthorController {

    private final AuthorService authors;
    private final BookService books;

    public AuthorController(AuthorService authors, BookService books) {
        this.authors = authors;
        this.books = books;
    }

    @GetMapping
    public List<AuthorResponse> list() {
        return authors.list().stream().map(BookMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public AuthorResponse get(@PathVariable("id") int id) {
        return BookMapper.toResponse(authors.get(id));
    }

    @GetMapping("/{id}/books")
    public List<BookResponse> booksOf(@PathVariable("id") int id) {
        return books.byAuthor(id);
    }
}
