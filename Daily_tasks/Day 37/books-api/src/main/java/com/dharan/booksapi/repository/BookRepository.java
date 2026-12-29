package com.dharan.booksapi.repository;

import com.dharan.booksapi.model.Book;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Integer> {

    List<Book> findByAuthorNameContainingIgnoreCase(String author);

    List<Book> findByAuthorIdOrderById(Integer authorId);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Integer id);

    @Query(value = """
            select b from Book b join fetch b.author a
            where (:title is null or lower(b.title) like lower(concat('%', :title, '%')))
              and (:author is null or lower(a.name) like lower(concat('%', :author, '%')))
              and (:year is null or b.publishedYear = :year)
            """,
            countQuery = """
            select count(b) from Book b join b.author a
            where (:title is null or lower(b.title) like lower(concat('%', :title, '%')))
              and (:author is null or lower(a.name) like lower(concat('%', :author, '%')))
              and (:year is null or b.publishedYear = :year)
            """)
    Page<Book> search(@Param("title") String title, @Param("author") String author, @Param("year") Integer year,
                      Pageable pageable);
}
