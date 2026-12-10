package com.dharan.analytics.repository;

import com.dharan.analytics.model.Student;
import java.util.List;
import java.util.Optional;

public class InMemoryStudentRepository implements StudentRepository {
    private final List<Student> students = List.of(
            new Student(101, "Arun", "IT", 5, 88, 92, 85),
            new Student(102, "Bala", "CSE", 5, 76, 81, 79),
            new Student(103, "Charan", "ECE", 5, 67, 72, 70),
            new Student(104, "Deepa", "IT", 5, 95, 91, 98),
            new Student(105, "Ezhil", "CSE", 5, 89, 86, 90),
            new Student(106, "Farah", "EEE", 5, 78, 74, 82),
            new Student(107, "Gokul", "ECE", 5, 84, 88, 80),
            new Student(108, "Hari", "EEE", 5, 69, 73, 71),
            new Student(109, "Indhu", "IT", 5, 82, 87, 89),
            new Student(110, "Jeeva", "CSE", 5, 93, 90, 94)
    );

    @Override
    public List<Student> findAll() {
        return students;
    }

    @Override
    public Optional<Student> findById(int id) {
        return students.stream()
                .filter(student -> student.getStudentId() == id)
                .findFirst();
    }
}