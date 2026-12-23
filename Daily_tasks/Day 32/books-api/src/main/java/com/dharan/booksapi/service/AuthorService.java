package com.dharan.booksapi.service;

import com.dharan.booksapi.model.Author;
import com.dharan.booksapi.repository.AuthorRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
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

    public List<Author> list() {
        return repository.findAll(Sort.by("id"));
    }

    public Author get(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No author with id " + id));
    }

    @Transactional
    public Author findOrCreate(String name) {
        return repository.findByNameIgnoreCase(name).orElseGet(() -> repository.save(new Author(name)));
    }
}
