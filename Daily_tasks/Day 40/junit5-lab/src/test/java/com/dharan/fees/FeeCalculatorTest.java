package com.dharan.fees;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("FeeCalculator")
class FeeCalculatorTest {

    private static BigDecimal standardRate;
    private FeeCalculator calculator;

    @BeforeAll
    static void initSharedRates() {
        standardRate = new BigDecimal("1000");
    }

    @BeforeEach
    void setUp() {
        calculator = new FeeCalculator();
    }

    @AfterEach
    void tearDown() {
        calculator = null;
    }

    @ParameterizedTest(name = "{0} day(s) at {1}, member={2} -> {3}")
    @CsvSource({
            "1,  1000, false, 1000.00",
            "6,  1000, false, 6000.00",
            "7,  1000, false, 6300.00",
            "13, 1000, false, 11700.00",
            "14, 1000, false, 11900.00",
            "30, 1000, false, 25500.00",
            "1,  1000, true,  950.00",
            "7,  1000, true,  5985.00",
            "14, 1000, true,  11305.00",
            "3,  1250.50, true, 3563.93"
    })
    @DisplayName("calculates total fee across normal, discount boundary, and member cases")
    void calculatesTotalAcrossBoundaries(int days, BigDecimal rate, boolean member, BigDecimal expected) {
        BigDecimal actual = calculator.calculateTotal(days, rate, member);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "rejects invalid total inputs: days={0}, rate={1}")
    @MethodSource("invalidTotalInputs")
    @DisplayName("rejects out-of-range days and non-positive or null rates")
    void rejectsInvalidTotalInputs(int days, BigDecimal rate, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculateTotal(days, rate, false));
        assertEquals(expectedMessage, ex.getMessage());
    }

    static Stream<Arguments> invalidTotalInputs() {
        return Stream.of(
                Arguments.of(0, new BigDecimal("1000"), "Days must be between 1 and 30"),
                Arguments.of(-3, new BigDecimal("1000"), "Days must be between 1 and 30"),
                Arguments.of(31, new BigDecimal("1000"), "Days must be between 1 and 30"),
                Arguments.of(5, BigDecimal.ZERO, "Daily rate must be positive"),
                Arguments.of(5, new BigDecimal("-100"), "Daily rate must be positive"),
                Arguments.of(5, null, "Daily rate must be positive"));
    }

    @Test
    @DisplayName("calculates late fees at zero and positive day boundaries")
    void calculatesLateFees() {
        BigDecimal zeroLate = calculator.calculateLateFee(standardRate, 0);
        BigDecimal oneDayLate = calculator.calculateLateFee(standardRate, 1);
        BigDecimal threeDaysLate = calculator.calculateLateFee(new BigDecimal("1200"), 3);

        assertAll(
                () -> assertEquals(new BigDecimal("0.00"), zeroLate),
                () -> assertEquals(new BigDecimal("1500.00"), oneDayLate),
                () -> assertEquals(new BigDecimal("5400.00"), threeDaysLate));
    }

    @Test
    @DisplayName("rejects negative late days and invalid rates for late fee")
    void rejectsInvalidLateFeeInputs() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.calculateLateFee(standardRate, -1)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.calculateLateFee(BigDecimal.ZERO, 2)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.calculateLateFee(null, 2)));
    }
}
