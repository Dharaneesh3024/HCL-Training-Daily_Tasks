# Online Course Enrollment and Analytics Management System

A SQL database for managing students, courses, enrollments and payments, with analytics queries, a view, an index and transactions. Written and tested on MySQL 8.0.

## Files

| File | Purpose |
|------|---------|
| 01_schema.sql | Creates the database and the four tables with all constraints |
| 02_seed.sql | 12 students, 5 courses, 18 enrollments and 18 payments |
| 03_queries.sql | Filtering, joins, grouping, aggregation and subqueries |
| 04_view_and_index.sql | Reporting view, index and EXPLAIN |
| 05_transactions.sql | COMMIT, ROLLBACK, SAVEPOINT and an atomic enrollment procedure |
| 06_crud.sql | Create, read, update and delete operations |

The files are meant to be executed in this order.

## Tables

| Table | Key columns |
|-------|-------------|
| student | student_id (PK), student_name, department, email (UNIQUE), admission_date |
| course | course_id (PK), course_name (UNIQUE), category, course_fee |
| enrollment | enrollment_id (PK), student_id (FK), course_id (FK), enrollment_date, status |
| payment | payment_id (PK), enrollment_id (FK), amount, payment_date, payment_status |

## Constraints

| Table | Rules |
|-------|-------|
| student | UNIQUE email, CHECK on email format |
| course | UNIQUE course name, CHECK course_fee greater than 0 |
| enrollment | UNIQUE (course_id, student_id) to block duplicate enrollment, CHECK status in ENROLLED, COMPLETED, DROPPED, DEFAULT ENROLLED |
| payment | CHECK amount greater than 0, CHECK status in SUCCESS, PENDING, FAILED, DEFAULT PENDING |

Foreign keys: enrollment to student and course use ON DELETE RESTRICT, so records in use cannot be removed. payment to enrollment uses ON DELETE CASCADE.

## Task Coverage

| Task | Where |
|------|-------|
| Students of one department | WHERE department = 'CSE' |
| Courses with fee between 5000 and 20000 | BETWEEN |
| Students in multiple courses | INNER JOIN with GROUP BY and HAVING |
| All students including those not enrolled | LEFT JOIN |
| Course-wise enrollment report | GROUP BY with COUNT |
| Courses with more than three enrollments | HAVING |
| Total revenue from successful payments | SUM, result 167500.00 |
| View of student, course, enrollment date and payment status | vw_student_enrollment_payment |
| Index for enrollment search | idx_enrollment_student_date on (student_id, enrollment_date) |
| Transactions | COMMIT, ROLLBACK, SAVEPOINT and sp_enroll_and_pay |
| Enrolled but payment not completed | NOT EXISTS subquery on successful payments |

Additional subqueries cover courses above the average fee, students in the most popular course, and students who never enrolled.

## Sample Data Highlights

- Java Full Stack Development and Python for Data Science have 5 enrollments each, SQL and Database Design has 4.
- Students 11 and 12 have no enrollments at first, which shows the LEFT JOIN result.
- Five enrollments have no successful payment: four PENDING and one FAILED for a dropped enrollment.

## Transactions and ACID

- Atomicity: enrollment and payment are inserted together or not at all.
- Consistency: CHECK, UNIQUE and FOREIGN KEY rules reject invalid data.
- Isolation: the course row is locked with FOR UPDATE inside sp_enroll_and_pay.
- Durability: committed changes persist after COMMIT.
- A duplicate enrollment fails on the UNIQUE rule and the exit handler rolls the whole transaction back.
