package com.dharan.rentalservice;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dharan.rentalservice.dto.BookingRequest;
import com.dharan.rentalservice.model.Vehicle;
import com.dharan.rentalservice.repository.VehicleRepository;
import com.dharan.rentalservice.service.BookingService;
import java.math.BigDecimal;
import java.time.LocalDate;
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
@ActiveProfiles({"dev", "test"})
class BookingConcurrencyTest {

    @Autowired
    private BookingService bookings;

    @Autowired
    private VehicleRepository vehicles;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    @AfterEach
    void resetData() {
        jdbc.update("delete from booking");
        jdbc.update("update vehicle set version = 0");
        jdbc.update("update vehicle set daily_rate = 1800 where id = 1");
    }

    @Test
    void staleVersionIsRejected() {
        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        Vehicle first = tx.execute(status -> vehicles.findById(1).orElseThrow());
        Vehicle second = tx.execute(status -> vehicles.findById(1).orElseThrow());

        first.setDailyRate(first.getDailyRate().add(BigDecimal.TEN));
        vehicles.save(first);

        second.setActive(false);
        assertThatThrownBy(() -> vehicles.save(second)).isInstanceOf(ObjectOptimisticLockingFailureException.class);
    }

    @Test
    void onlyOneOfManyRequestsGetsTheSameDates() throws Exception {
        int racers = 4;
        BookingRequest request = new BookingRequest(1, LocalDate.of(2027, 4, 1), LocalDate.of(2027, 4, 4));
        ExecutorService pool = Executors.newFixedThreadPool(racers);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < racers; i++) {
            futures.add(pool.submit(() -> {
                start.await();
                try {
                    bookings.create(3, request);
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
        assertThat(jdbc.queryForObject("select count(*) from booking where vehicle_id = 3", Integer.class)).isEqualTo(1);
    }
}
