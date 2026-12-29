package com.dharan.booksapi.repository;

import com.dharan.booksapi.model.Author;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuthorRepository extends JpaRepository<Author, Integer> {

    Optional<Author> findByNameIgnoreCase(String name);

    @Query("select distinct a from Author a left join fetch a.books order by a.id")
    List<Author> findAllWithBooks();

    @Query("select a from Author a left join fetch a.books where a.id = :id")
    Optional<Author> findByIdWithBooks(@Param("id") Integer id);
}
