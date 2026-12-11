# Student Performance Analytics and Management System

A Java 17 console application that manages student academic records and generates performance analytics using lambdas, the Streams API, Optional and CompletableFuture.

## Project Structure

```
src/com/dharan/analytics/
  Main.java
  model/        Student, Grade, DepartmentReport
  data/         StudentData
  repository/   StudentRepository
  service/      AnalyticsService, ReportService
  view/         ConsolePrinter
```

## Student Record

Each student has an ID, name, department, semester and marks in three subjects. Marks are validated to stay between 0 and 100. Total marks, percentage and grade are derived from the marks.

| Percentage | Grade |
|------------|-------|
| 75 and above | DISTINCTION |
| 60 to 74.99 | FIRST_CLASS |
| 50 to 59.99 | SECOND_CLASS |
| 40 to 49.99 | PASS |
| Below 40 | FAIL |

## Features

| Requirement | Implementation |
|-------------|----------------|
| 10 or more records | 12 student records in StudentData |
| Display all students | Formatted table from ConsolePrinter |
| Score above 75 percent | Predicate passed to a stream filter |
| Average marks | mapToDouble followed by average |
| Highest total | Stream max with a Comparator, returned as Optional |
| Group by department | Collectors.groupingBy into a sorted map |
| Sort by total marks | Comparator with reversed order and name as tie breaker |
| Missing record handling | Optional lookup with map and orElse |
| Department-wise report | Per-department count, averages, highest total, topper and distinctions |
| Asynchronous report | Two CompletableFuture tasks combined with thenCombine |
| Immutable collections | List.of, toList, toUnmodifiableMap and unmodifiable grouped maps |

## Output Sections

1. All student records
2. Students above 75 percent
3. Average total and percentage
4. Student with the highest total
5. Students grouped by department
6. Students ranked by total marks
7. Grade distribution
8. Student lookup using Optional
9. Department-wise performance report with top performers

## Notes

- The Student class is final and holds its marks in an immutable list.
- The repository rejects duplicate student IDs.
- The report is built from two independent asynchronous tasks on a fixed thread pool, and a failure in either one is handled with exceptionally.
