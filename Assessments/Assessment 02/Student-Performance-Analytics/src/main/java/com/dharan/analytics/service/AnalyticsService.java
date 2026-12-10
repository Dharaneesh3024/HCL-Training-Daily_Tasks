package com.dharan.analytics.service;

import com.dharan.analytics.model.DepartmentReport;
import com.dharan.analytics.model.Student;
import com.dharan.analytics.repository.StudentRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AnalyticsService {
    private final StudentRepository repository;

    public AnalyticsService(StudentRepository repository) {
        this.repository = repository;
    }

    public List<Student> allStudents() {
        return repository.findAll();
    }

    public Predicate<Student> scoredAbove(double percentage) {
        return student -> student.percentage() > percentage;
    }

    public List<Student> studentsAbove75() {
        return repository.findAll().stream()
                .filter(scoredAbove(75))
                .toList();
    }

    public double averageMarks() {
        return repository.findAll().stream()
                .mapToDouble(Student::totalMarks)
                .average()
                .orElse(0);
    }

    public Optional<Student> topper() {
        return repository.findAll().stream()
                .max(Comparator.comparingDouble(Student::totalMarks));
    }

    public Map<String, List<Student>> studentsByDepartment() {
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(Student::getDepartment));
    }

    public List<Student> sortedByTotalMarks() {
        return repository.findAll().stream()
                .sorted(Comparator.comparingDouble(Student::totalMarks).reversed()
                        .thenComparing(Student::getStudentName))
                .toList();
    }

    public Optional<Student> findStudent(int id) {
        return repository.findById(id);
    }

    public List<DepartmentReport> departmentReport() {
        return studentsByDepartment().entrySet().stream()
                .map(entry -> {
                    List<Student> students = entry.getValue();
                    Student bestStudent = students.stream()
                            .max(Comparator.comparingDouble(Student::totalMarks))
                            .orElseThrow();

                    double averageMarks = students.stream()
                            .mapToDouble(Student::totalMarks)
                            .average()
                            .orElse(0);

                    double averagePercentage = students.stream()
                            .mapToDouble(Student::percentage)
                            .average()
                            .orElse(0);

                    return new DepartmentReport(
                            entry.getKey(),
                            students.size(),
                            averageMarks,
                            averagePercentage,
                            bestStudent.getStudentName(),
                            bestStudent.totalMarks()
                    );
                })
                .toList();
    }
}
