# Assignment 5 - SQL and Database

Student, course and enrollment database with queries, joins, a course-wise report and a transaction demonstration. Tested on MySQL 8.0.

## Files

| File | Covers |
|------|--------|
| 1_schema_and_data.sql | Tables with primary and foreign keys, 12 students, 6 courses, 20 enrollments |
| 2_queries.sql | WHERE, IN, BETWEEN, LIKE, INNER JOIN, LEFT JOIN, course-wise report |
| 3_transaction.sql | COMMIT and ROLLBACK in a separate test database |

Run the files in this order.

## Tables

| Table | Columns |
|-------|---------|
| student | student_id (PK), student_name, department, email (UNIQUE), city, cgpa |
| course | course_id (PK), course_name (UNIQUE), department, credits |
| enrollment | enrollment_id (PK), student_id (FK), course_id (FK), enrollment_date, marks |

A student can enroll in many courses and a course can have many students. UNIQUE (student_id, course_id) stops the same enrollment being added twice.

## Queries

| Task | Query |
|------|-------|
| WHERE | CSE students with cgpa above 8.5 |
| IN | Students from IT and ECE |
| BETWEEN | Students with cgpa from 7.5 to 9.0 |
| LIKE | Student names starting with A |
| INNER JOIN | Student, course, enrollment date and marks |
| LEFT JOIN | All students, including two with no course |
| Course report | Students enrolled and average marks per course, courses with at least 3 students |

## Transaction Demo

The test database starts with a course that has 2 seats. A committed enrollment keeps its seat deduction. A rolled back enrollment is undone along with its seat update, leaving 1 seat and 1 enrollment.
