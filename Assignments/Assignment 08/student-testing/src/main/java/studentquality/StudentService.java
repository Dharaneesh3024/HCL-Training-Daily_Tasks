package studentquality;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final GradeCalculator calculator;

    public StudentService(StudentRepository repository, GradeCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    public Student register(String name, int marks) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }
        String grade = calculator.gradeFor(marks);
        return repository.save(new Student(null, name.trim(), marks, grade));
    }

    public Student getStudent(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
    }

    public List<Student> getAll() {
        return repository.findAll();
    }

    public List<Student> getPassed() {
        return repository.findAll().stream()
                .filter(s -> calculator.isPass(s.marks()))
                .toList();
    }

    public double averageMarks() {
        return repository.findAll().stream()
                .mapToInt(Student::marks)
                .average()
                .orElse(0.0);
    }
}
