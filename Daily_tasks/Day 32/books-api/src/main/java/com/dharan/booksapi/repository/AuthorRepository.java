package com.dharan.booksapi.repository;

import com.dharan.booksapi.model.Author;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Integer> {

    Optional<Author> findByNameIgnoreCase(String name);
}
