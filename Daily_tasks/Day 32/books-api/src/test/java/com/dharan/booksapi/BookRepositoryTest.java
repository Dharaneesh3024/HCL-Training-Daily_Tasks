package com.dharan.booksapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.dharan.booksapi.model.Author;
import com.dharan.booksapi.model.Book;
import com.dharan.booksapi.repository.AuthorRepository;
import com.dharan.booksapi.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookRepositoryTest {

    @Autowired
    private BookRepository books;

    @Autowired
    private AuthorRepository authors;

    @Test
    void searchCombinesFilters() {
        assertThat(books.search("farm", "orwell", 1945)).hasSize(1);
        assertThat(books.search(null, "orwell", null)).hasSize(2);
        assertThat(books.search(null, null, null)).hasSize(3);
    }

    @Test
    void derivedQueriesFindByAuthor() {
        assertThat(books.findByAuthorNameContainingIgnoreCase("MARTIN")).hasSize(1);
        Author orwell = authors.findByNameIgnoreCase("george orwell").orElseThrow();
        assertThat(books.findByAuthorIdOrderById(orwell.getId())).extracting(Book::getTitle)
                .containsExactly("Nineteen Eighty-Four", "Animal Farm");
    }

    @Test
    void isbnChecks() {
        assertThat(books.existsByIsbn("9780132350884")).isTrue();
        assertThat(books.existsByIsbn("0000000000")).isFalse();
    }

    @Test
    void savedBookGetsGeneratedId() {
        Author author = authors.findByNameIgnoreCase("Robert C. Martin").orElseThrow();
        Book saved = books.save(new Book("Clean Architecture", author, "9780134494166", 2017));
        assertThat(saved.getId()).isNotNull();
    }
}
