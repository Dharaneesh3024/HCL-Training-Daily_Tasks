package com.dharan.booksapi;

import static org.assertj.core.api.Assertions.assertThat;

import com.dharan.booksapi.model.Author;
import com.dharan.booksapi.model.Book;
import com.dharan.booksapi.repository.AuthorRepository;
import com.dharan.booksapi.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
        assertThat(books.search("farm", "orwell", 1945, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(1);
        assertThat(books.search(null, "orwell", null, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(2);
        assertThat(books.search(null, null, null, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(3);
    }

    @Test
    void searchPagesAndSorts() {
        Page<Book> first = books.search(null, null, null, PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "title")));
        assertThat(first.getContent()).extracting(Book::getTitle).containsExactly("Nineteen Eighty-Four", "Clean Code");
        assertThat(first.getTotalPages()).isEqualTo(2);
        Page<Book> second = books.search(null, null, null, PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "title")));
        assertThat(second.getContent()).extracting(Book::getTitle).containsExactly("Animal Farm");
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
