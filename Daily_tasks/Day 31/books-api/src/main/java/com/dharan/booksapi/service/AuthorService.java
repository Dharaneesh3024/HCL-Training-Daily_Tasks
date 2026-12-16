package com.dharan.booksapi.service;

import com.dharan.booksapi.model.Author;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthorService {

    private final Map<Integer, Author> authors = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public List<Author> list() {
        return authors.values().stream().sorted(Comparator.comparingInt(Author::id)).toList();
    }

    public Author get(int id) {
        Author author = authors.get(id);
        if (author == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No author with id " + id);
        }
        return author;
    }

    public synchronized Author findOrCreate(String name) {
        return authors.values().stream()
                .filter(a -> a.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> {
                    Author created = new Author(nextId.getAndIncrement(), name);
                    authors.put(created.id(), created);
                    return created;
                });
    }
}
