package studentquality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    private StudentService service;

    @BeforeEach
    void setUp() {
        service = new StudentService(repository, new GradeCalculator());
    }

    @Test
    void registerSavesStudentWithTrimmedNameAndGrade() {
        when(repository.save(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            return new Student(1L, s.name(), s.marks(), s.grade());
        });

        Student saved = service.register("  Arun  ", 78);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(repository).save(captor.capture());
        assertEquals("Arun", captor.getValue().name());
        assertEquals(78, captor.getValue().marks());
        assertEquals("A", captor.getValue().grade());
        assertEquals(1L, saved.id());
    }

    @Test
    void registerRejectsBlankNameWithoutTouchingRepository() {
        assertThrows(IllegalArgumentException.class, () -> service.register("   ", 60));
        verifyNoInteractions(repository);
    }

    @Test
    void registerRejectsNullName() {
        assertThrows(IllegalArgumentException.class, () -> service.register(null, 60));
        verify(repository, never()).save(any());
    }

    @Test
    void registerRejectsMarksAboveHundred() {
        assertThrows(IllegalArgumentException.class, () -> service.register("Bhavana", 120));
        verify(repository, never()).save(any());
    }

    @Test
    void getStudentReturnsStudentWhenPresent() {
        when(repository.findById(5L)).thenReturn(Optional.of(new Student(5L, "Charan", 91, "A")));

        Student found = service.getStudent(5L);

        assertEquals("Charan", found.name());
        verify(repository).findById(5L);
    }

    @Test
    void getStudentThrowsWhenMissing() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        StudentNotFoundException ex = assertThrows(StudentNotFoundException.class,
                () -> service.getStudent(9L));

        assertEquals("Student with id 9 was not found", ex.getMessage());
    }

    @Test
    void getAllReturnsWhatTheRepositoryHolds() {
        List<Student> stored = List.of(
                new Student(1L, "Arun", 78, "A"),
                new Student(2L, "Divya", 50, "B"));
        when(repository.findAll()).thenReturn(stored);

        assertEquals(stored, service.getAll());
    }

    @Test
    void getPassedKeepsOnlyStudentsAtOrAboveThePassMark() {
        when(repository.findAll()).thenReturn(List.of(
                new Student(1L, "Arun", 78, "A"),
                new Student(2L, "Bhavana", 49, "F"),
                new Student(3L, "Divya", 50, "B"),
                new Student(4L, "Eswar", 0, "F")));

        List<String> names = service.getPassed().stream().map(Student::name).toList();

        assertEquals(List.of("Arun", "Divya"), names);
    }

    @Test
    void averageMarksCoversAllStudents() {
        when(repository.findAll()).thenReturn(List.of(
                new Student(1L, "Arun", 40, "F"),
                new Student(2L, "Divya", 60, "B"),
                new Student(3L, "Janani", 80, "A")));

        assertEquals(60.0, service.averageMarks(), 0.0001);
    }

    @Test
    void averageMarksIsZeroWhenThereAreNoStudents() {
        when(repository.findAll()).thenReturn(List.of());

        assertEquals(0.0, service.averageMarks(), 0.0001);
    }
}
