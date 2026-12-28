package studentquality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest(name = "{0} marks gives grade {1}")
    @CsvSource({
            "0, F",
            "49, F",
            "50, B",
            "74, B",
            "75, A",
            "100, A"
    })
    void gradeAtBoundaryMarks(int marks, String expectedGrade) {
        assertEquals(expectedGrade, calculator.gradeFor(marks));
    }

    @ParameterizedTest(name = "{0} marks pass is {1}")
    @CsvSource({
            "0, false",
            "49, false",
            "50, true",
            "74, true",
            "75, true",
            "100, true"
    })
    void passDecisionAtBoundaryMarks(int marks, boolean expectedPass) {
        assertEquals(expectedPass, calculator.isPass(marks));
    }

    @ParameterizedTest(name = "{0} marks is rejected")
    @ValueSource(ints = {-1, 101, Integer.MIN_VALUE, Integer.MAX_VALUE})
    void gradeRejectsMarksOutsideRange(int marks) {
        assertThrows(IllegalArgumentException.class, () -> calculator.gradeFor(marks));
    }

    @ParameterizedTest(name = "{0} marks is rejected for pass check")
    @ValueSource(ints = {-1, 101})
    void passCheckRejectsMarksOutsideRange(int marks) {
        assertThrows(IllegalArgumentException.class, () -> calculator.isPass(marks));
    }

    @Test
    void gradeMessageContainsTheInvalidValue() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> calculator.gradeFor(150));
        assertEquals("Marks must be between 0 and 100 but was 150", ex.getMessage());
    }
}
