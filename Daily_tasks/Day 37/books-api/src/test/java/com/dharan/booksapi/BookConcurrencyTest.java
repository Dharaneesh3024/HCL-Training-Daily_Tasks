package com.dharan.booksapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dharan.booksapi.model.Book;
import com.dharan.booksapi.repository.BookRepository;
import com.dharan.booksapi.service.LoanService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@ActiveProfiles("test")
class BookConcurrencyTest {

    @Autowired
    private BookRepository books;

    @Autowired
    private LoanService loans;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    @AfterEach
    void resetData() {
        jdbc.update("delete from loans");
        jdbc.update("delete from members where email like 'racer%'");
        jdbc.update("update books set copies_available = 3, version = 0");
    }

    @Test
    void staleVersionIsRejected() {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        Book first = tx.execute(status -> books.findById(1).orElseThrow());
        Book second = tx.execute(status -> books.findById(1).orElseThrow());

        first.setCopiesAvailable(2);
        books.save(first);

        second.setCopiesAvailable(1);
        assertThatThrownBy(() -> books.save(second)).isInstanceOf(ObjectOptimisticLockingFailureException.class);

        assertThat(jdbc.queryForObject("select copies_available from books where id = 1", Integer.class)).isEqualTo(2);
        assertThat(jdbc.queryForObject("select version from books where id = 1", Integer.class)).isEqualTo(1);
    }

    @Test
    void onlyOneOfManyBorrowersGetsTheLastCopy() throws Exception {
        int racers = 4;
        List<Integer> memberIds = new ArrayList<>();
        for (int i = 1; i <= racers; i++) {
            jdbc.update("insert into members (name, email, max_loans) values (?, ?, 2)", "Racer " + i, "racer" + i + "@mail.com");
            memberIds.add(jdbc.queryForObject("select id from members where email = ?", Integer.class, "racer" + i + "@mail.com"));
        }
        jdbc.update("update books set copies_available = 1 where id = 3");

        ExecutorService pool = Executors.newFixedThreadPool(racers);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();
        for (int memberId : memberIds) {
            futures.add(pool.submit(() -> {
                start.await();
                try {
                    loans.borrow(memberId, 3);
                    succeeded.incrementAndGet();
                } catch (RuntimeException expected) {
                }
                return null;
            }));
        }
        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        pool.shutdown();

        assertThat(succeeded.get()).isEqualTo(1);
        assertThat(jdbc.queryForObject("select copies_available from books where id = 3", Integer.class)).isZero();
        assertThat(jdbc.queryForObject("select count(*) from loans where book_id = 3", Integer.class)).isEqualTo(1);
    }
}
