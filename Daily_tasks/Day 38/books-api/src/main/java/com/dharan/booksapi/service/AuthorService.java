package com.dharan.booksapi.service;

import com.dharan.booksapi.dto.AuthorResponse;
import com.dharan.booksapi.mapper.BookMapper;
import com.dharan.booksapi.model.Author;
import com.dharan.booksapi.repository.AuthorRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    public List<AuthorResponse> list() {
        return repository.findAllWithBooks().stream().map(BookMapper::toAuthorResponse).toList();
    }

    public AuthorResponse get(int id) {
        return BookMapper.toAuthorResponse(repository.findByIdWithBooks(id).orElseThrow(() -> notFound(id)));
    }

    public void requireExists(int id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
    }

    @Transactional
    public Author findOrCreate(String name) {
        return repository.findByNameIgnoreCase(name).orElseGet(() -> repository.save(new Author(name)));
    }

    private static ResponseStatusException notFound(int id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "No author with id " + id);
    }
}
