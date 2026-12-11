USE course_enrollment_db;

SELECT 'CREATE: add a new course' AS operation;
INSERT INTO course (course_name, category, course_fee) VALUES ('Machine Learning Basics', 'Data Science', 16500.00);
SELECT * FROM course WHERE course_name = 'Machine Learning Basics';

SELECT 'READ: courses in the Data Science category' AS operation;
SELECT course_id, course_name, course_fee FROM course WHERE category = 'Data Science' ORDER BY course_id;

SELECT 'UPDATE: raise the fee of the new course' AS operation;
UPDATE course SET course_fee = 17500.00 WHERE course_name = 'Machine Learning Basics';
SELECT course_name, course_fee FROM course WHERE course_name = 'Machine Learning Basics';

SELECT 'UPDATE: mark a pending payment as successful' AS operation;
UPDATE payment SET payment_status = 'SUCCESS', payment_date = '2025-02-14' WHERE payment_id = 4;
SELECT payment_id, enrollment_id, amount, payment_status FROM payment WHERE payment_id = 4;

SELECT 'DELETE: remove the new course' AS operation;
DELETE FROM course WHERE course_name = 'Machine Learning Basics';
SELECT COUNT(*) AS courses_remaining FROM course;

SELECT 'DELETE blocked: a course with enrollments cannot be removed' AS operation;
DELETE FROM course WHERE course_id = 101;
