package com.dharan.booksapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.dharan.booksapi.repository.AuthorRepository;
import com.dharan.booksapi.service.AuthorService;
import com.dharan.booksapi.service.BookService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class NPlusOneTest {

    @Autowired
    private EntityManager em;

    @Autowired
    private EntityManagerFactory emf;

    @Autowired
    private AuthorRepository authors;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private BookService bookService;

    private Statistics statistics;

    @BeforeEach
    void resetStatistics() {
        statistics = emf.unwrap(SessionFactory.class).getStatistics();
        em.clear();
        statistics.clear();
    }

    @Test
    void lazyLoopRunsOneQueryPerAuthor() {
        int authorCount = authors.findAll().size();
        authors.findAll().forEach(a -> a.getBooks().size());
        assertThat(statistics.getPrepareStatementCount()).isGreaterThan(authorCount);
    }

    @Test
    void fetchJoinLoadsAuthorsWithBooksInOneQuery() {
        assertThat(authorService.list()).hasSize(2).allSatisfy(a -> assertThat(a.bookCount()).isPositive());
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void bookPageNeedsOnlyContentAndCountQueries() {
        assertThat(bookService.search(null, null, null, 0, 2, "title", "asc").content()).hasSize(2);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }
}
