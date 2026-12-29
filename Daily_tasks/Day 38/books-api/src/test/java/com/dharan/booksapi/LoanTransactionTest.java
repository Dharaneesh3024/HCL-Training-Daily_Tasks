package com.dharan.booksapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dharan.booksapi.service.LoanService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

@SpringBootTest
@ActiveProfiles("test")
class LoanTransactionTest {

    @Autowired
    private LoanService loans;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    @AfterEach
    void resetData() {
        jdbc.update("delete from loans");
        jdbc.update("update books set copies_available = 3, version = 0");
    }

    @Test
    void borrowTakesACopyAndRecordsTheLoan() {
        loans.borrow(1, 1);
        assertThat(copies(1)).isEqualTo(2);
        assertThat(count("select count(*) from loans where member_id = 1 and returned_on is null")).isEqualTo(1);
    }

    @Test
    void overTheLimitRollsBackTheCopyAndTheLoan() {
        loans.borrow(1, 1);
        loans.borrow(1, 2);

        assertThatThrownBy(() -> loans.borrow(1, 3))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.CONFLICT);

        assertThat(copies(3)).isEqualTo(3);
        assertThat(count("select count(*) from loans where member_id = 1")).isEqualTo(2);
    }

    @Test
    void noCopiesLeftIsRejected() {
        jdbc.update("update books set copies_available = 0 where id = 1");
        assertThatThrownBy(() -> loans.borrow(2, 1)).isInstanceOf(ResponseStatusException.class);
        assertThat(count("select count(*) from loans")).isZero();
    }

    @Test
    void returningGivesTheCopyBack() {
        int loanId = loans.borrow(1, 1).id();
        loans.giveBack(loanId);
        assertThat(copies(1)).isEqualTo(3);
        assertThatThrownBy(() -> loans.giveBack(loanId)).isInstanceOf(ResponseStatusException.class);
    }

    private int copies(int bookId) {
        return count("select copies_available from books where id = " + bookId);
    }

    private int count(String sql) {
        return jdbc.queryForObject(sql, Integer.class);
    }
}
