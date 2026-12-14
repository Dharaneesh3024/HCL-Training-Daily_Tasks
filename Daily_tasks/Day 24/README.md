# Assessment 02 - Java and SQL

Repository: https://github.com/Dharaneesh3024/HCL-Training-Daily_Tasks/tree/main/Assessments/Assessment%2002

Assessment 02 has two questions of 50 marks each, one on modern Java and one on SQL database development.

## Contents

```
Assessment 02/
  student-analytics/       Question 1, Java application
  course-enrollment-db/    Question 2, SQL database
```

## Question 1 - Student Performance Analytics and Management System (50 marks)

A Java 17 console application that manages student academic records and produces performance analytics using lambdas, the Streams API, Optional and CompletableFuture.

| Requirement | Implementation |
|-------------|----------------|
| Student class | ID, name, department, semester and marks in three subjects |
| At least 10 records | 12 student records |
| Display all students | Formatted table |
| Score above 75 percent | Predicate with a stream filter |
| Average marks | mapToDouble and average |
| Highest total | Stream max with Comparator, returned as Optional |
| Group by department | Collectors.groupingBy |
| Sort by total marks | Comparator |
| Missing records | Optional lookup |
| Department-wise report | Count, averages, highest total, topper and distinctions per department |
| Asynchronous report | CompletableFuture tasks combined with thenCombine |
| Immutable collections | List.of, toList and unmodifiable maps |

Output: student records, filtered results, department-wise statistics, toppers list and the performance report.

## Question 2 - Online Course Enrollment and Analytics Management System (50 marks)

A SQL database for student registrations, course details, enrollments and payments. Tested on MySQL 8.0.

| Table | Key columns |
|-------|-------------|
| student | student_id (PK), student_name, department, email (UNIQUE), admission_date |
| course | course_id (PK), course_name, category, course_fee |
| enrollment | enrollment_id (PK), student_id (FK), course_id (FK), enrollment_date, status |
| payment | payment_id (PK), enrollment_id (FK), amount, payment_date, payment_status |

Data: 12 students, 5 courses, 18 enrollments and 18 payments.

| Task | Approach |
|------|----------|
| Students of one department | WHERE |
| Fees between 5000 and 20000 | BETWEEN |
| Students in multiple courses | INNER JOIN with GROUP BY and HAVING |
| All students including unenrolled | LEFT JOIN |
| Course-wise enrollment report | GROUP BY with COUNT |
| Courses with more than three enrollments | HAVING |
| Revenue from successful payments | SUM |
| Student, course, date and payment status | View |
| Faster enrollment search | Index on student and enrollment date |
| Transactions | COMMIT, ROLLBACK, SAVEPOINT and an atomic enroll and pay procedure |
| Enrolled but payment not completed | NOT EXISTS subquery |

Files: 01_schema.sql, 02_seed.sql, 03_queries.sql, 04_view_and_index.sql, 05_transactions.sql and 06_crud.sql, run in that order.

## Commit

```
day-24: assessment-2
```
