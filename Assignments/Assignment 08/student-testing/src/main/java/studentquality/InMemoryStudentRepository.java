package studentquality;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryStudentRepository implements StudentRepository {

    private final Map<Long, Student> store = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public Student save(Student student) {
        long id = student.id() != null ? student.id() : sequence.incrementAndGet();
        Student stored = new Student(id, student.name(), student.marks(), student.grade());
        store.put(id, stored);
        return stored;
    }

    @Override
    public Optional<Student> findById(long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Student> findAll() {
        return store.values().stream()
                .sorted(Comparator.comparing(Student::id))
                .toList();
    }
}
