package com.dharan.analytics;

import com.dharan.analytics.model.Student;
import com.dharan.analytics.repository.InMemoryStudentRepository;
import com.dharan.analytics.service.AnalyticsService;

import java.util.concurrent.CompletableFuture;

public class Main {
    public static void main(String[] args) {
        AnalyticsService service = new AnalyticsService(new InMemoryStudentRepository());

        System.out.println("STUDENT DETAILS");
        service.allStudents().forEach(System.out::println);

        System.out.println("\nSTUDENTS SCORING ABOVE 75%");
        service.studentsAbove75().forEach(System.out::println);

        System.out.printf("%nAVERAGE TOTAL MARKS: %.2f%n", service.averageMarks());

        System.out.println("\nTOPPER");
        service.topper().ifPresentOrElse(
                System.out::println,
                () -> System.out.println("No student records available")
        );

        System.out.println("\nDEPARTMENT-WISE STUDENTS");
        service.studentsByDepartment().forEach((department, students) -> {
            System.out.println(department);
            students.forEach(System.out::println);
        });

        System.out.println("\nSTUDENTS SORTED BY TOTAL MARKS");
        service.sortedByTotalMarks().forEach(System.out::println);

        System.out.println("\nSEARCH STUDENT");
        service.findStudent(105).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Student not found")
        );

        System.out.println("\nSEARCH UNAVAILABLE STUDENT");
        service.findStudent(999).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Student not found")
        );

        System.out.println("\nDEPARTMENT PERFORMANCE REPORT");
        CompletableFuture<Void> report = CompletableFuture
                .supplyAsync(service::departmentReport)
                .thenAccept(reports -> reports.forEach(System.out::println));

        report.join();
    }
}
