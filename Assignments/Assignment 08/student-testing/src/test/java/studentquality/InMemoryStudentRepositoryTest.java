package studentquality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class InMemoryStudentRepositoryTest {

    private final InMemoryStudentRepository repository = new InMemoryStudentRepository();

    @Test
    void saveAssignsIncreasingIds() {
        Student first = repository.save(new Student(null, "Arun", 78, "A"));
        Student second = repository.save(new Student(null, "Divya", 50, "B"));

        assertEquals(1L, first.id());
        assertEquals(2L, second.id());
    }

    @Test
    void saveKeepsAnExistingId() {
        Student saved = repository.save(new Student(42L, "Gokul", 82, "A"));

        assertEquals(42L, saved.id());
        assertTrue(repository.findById(42L).isPresent());
    }

    @Test
    void findByIdReturnsEmptyForUnknownId() {
        assertTrue(repository.findById(7L).isEmpty());
    }

    @Test
    void findAllIsOrderedById() {
        repository.save(new Student(3L, "Charan", 91, "A"));
        repository.save(new Student(1L, "Arun", 78, "A"));
        repository.save(new Student(2L, "Divya", 50, "B"));

        List<Long> ids = repository.findAll().stream().map(Student::id).toList();

        assertEquals(List.of(1L, 2L, 3L), ids);
    }
}
