package com.carrental.junit;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.Pageable;

import com.carrental.model.Branch;
import com.carrental.model.Car;
import com.carrental.model.Customer;
import com.carrental.model.Rental;
import com.carrental.util.PaginationUtils;

/**
 * Demonstrates JUnit 5 core concepts using Car Rental domain & utility classes:
 * - Test structure (@DisplayName, @Nested, Arrange-Act-Assert)
 * - Assertions (assertEquals, assertTrue, assertFalse, assertNotNull, assertThrows, assertAll)
 * - Lifecycle annotations (@BeforeAll, @BeforeEach, @AfterEach, @AfterAll)
 * - Parameterized tests (@ParameterizedTest, @ValueSource, @CsvSource, @NullAndEmptySource)
 */
@DisplayName("Rental & Pagination Tests")
class RentalAndPaginationTest {

    private Car sampleCar;
    private Customer sampleCustomer;

    @BeforeAll
    static void beforeAll() {
        System.out.println(">>> @BeforeAll: Starting RentalAndPaginationTest");
    }

    @AfterAll
    static void afterAll() {
        System.out.println(">>> @AfterAll: Finished RentalAndPaginationTest");
    }

    @BeforeEach
    void setUp() {
        // Arrange common test fixtures before each test
        Branch branch = new Branch("Downtown Hub", "120 Main St", "Bengaluru", "080-41112200");
        branch.setId(1);

        sampleCar = new Car(1, "Toyota", "Camry", 3000.0, true);
        sampleCar.setBranch(branch);

        sampleCustomer = new Customer(1, "Alice", "alice@example.com", "9876543210");
        sampleCustomer.setLicenseNumber("KA01-20240001");
        sampleCustomer.setLicenseExpiryDate(LocalDate.now().plusYears(2));
    }

    @AfterEach
    void tearDown() {
        sampleCar = null;
        sampleCustomer = null;
    }

    @Nested
    @DisplayName("Rental Charge & State Assertions")
    class RentalAssertionTests {

        @Test
        @DisplayName("Should calculate final amount accurately from base amount and extra charges")
        void shouldCalculateFinalAmount() {
            // Arrange
            Rental rental = new Rental(
                    sampleCustomer,
                    sampleCar,
                    LocalDate.now().plusDays(1),
                    LocalDate.now().plusDays(4),
                    9000.0,
                    "ACTIVE"
            );

            // Act
            rental.setExtraCharges(1250.50);

            // Assert (assertAll reports every failure together)
            assertAll("rental amounts",
                    () -> assertNotNull(rental.getCar(), "Car should be linked to rental"),
                    () -> assertEquals(9000.0, rental.getBaseAmount(), 0.01),
                    () -> assertEquals(10250.50, rental.getFinalAmount(), 0.01),
                    () -> assertEquals("ACTIVE", rental.getStatus()),
                    () -> assertFalse(rental.isDamageReported())
            );
        }

        @Test
        @DisplayName("Should treat null extra charge fields safely as zero")
        void shouldDefaultNewRentalFlagsSafely() {
            // Arrange
            Rental rental = new Rental();

            // Act & Assert
            assertAll("default values",
                    () -> assertEquals(0.0, rental.getBaseAmount()),
                    () -> assertEquals(0.0, rental.getLateFee()),
                    () -> assertEquals(0.0, rental.getFuelCharge()),
                    () -> assertEquals(0.0, rental.getDamageCharge()),
                    () -> assertFalse(rental.isDamageReported())
            );
        }
    }

    @Nested
    @DisplayName("PaginationUtils Parameterized Tests")
    class PaginationParameterizedTests {

        private final Set<String> allowedFields = Set.of("id", "brand", "model", "pricePerDay");

        @ParameterizedTest(name = "Should reject invalid page index: {0}")
        @ValueSource(ints = {-1, -5, -100})
        @DisplayName("Should throw IllegalArgumentException for negative page numbers")
        void shouldRejectNegativePage(int invalidPage) {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> PaginationUtils.createPageable(invalidPage, 10, "id", "asc", allowedFields)
            );
            assertTrue(ex.getMessage().contains("negative"));
        }

        @ParameterizedTest(name = "Should reject invalid page size: {0}")
        @ValueSource(ints = {0, -1, 101, 500})
        @DisplayName("Should throw IllegalArgumentException for out-of-range page sizes")
        void shouldRejectInvalidPageSize(int invalidSize) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> PaginationUtils.createPageable(0, invalidSize, "id", "asc", allowedFields)
            );
        }

        @ParameterizedTest(name = "page={0}, size={1}, sortBy={2}, direction={3}")
        @CsvSource({
                "0, 10, id, asc",
                "1, 20, brand, desc",
                "2, 50, pricePerDay, ASC",
                "0, 100, model, DESC"
        })
        @DisplayName("Should create valid Pageable for allowed inputs")
        void shouldCreateValidPageable(int page, int size, String sortBy, String direction) {
            // Act
            Pageable pageable = PaginationUtils.createPageable(page, size, sortBy, direction, allowedFields);

            // Assert
            assertAll("pageable properties",
                    () -> assertEquals(page, pageable.getPageNumber()),
                    () -> assertEquals(size, pageable.getPageSize()),
                    () -> assertNotNull(pageable.getSort().getOrderFor(sortBy))
            );
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("Should default sortBy to 'id' when null, empty, or blank")
        void shouldDefaultSortByToId(String sortBy) {
            Pageable pageable = PaginationUtils.createPageable(0, 10, sortBy, "asc", allowedFields);
            assertNotNull(pageable.getSort().getOrderFor("id"));
        }
    }
}
