USE course_enrollment_db;

CREATE OR REPLACE VIEW vw_student_enrollment_payment AS
SELECT s.student_name, c.course_name, e.enrollment_date, p.payment_status
FROM enrollment e
INNER JOIN student s ON s.student_id = e.student_id
INNER JOIN course c ON c.course_id = e.course_id
LEFT JOIN payment p ON p.enrollment_id = e.enrollment_id;

SELECT 'View: student, course, enrollment date and payment status' AS task;
SELECT * FROM vw_student_enrollment_payment ORDER BY student_name, enrollment_date;

SELECT 'View used with a filter' AS task;
SELECT student_name, course_name, enrollment_date
FROM vw_student_enrollment_payment
WHERE payment_status = 'PENDING';

CREATE INDEX idx_enrollment_student_date ON enrollment (student_id, enrollment_date);

SELECT 'Indexes on the enrollment table' AS task;
SHOW INDEX FROM enrollment;

SELECT 'EXPLAIN: enrollment search by student' AS task;
EXPLAIN SELECT enrollment_id, course_id, enrollment_date
FROM enrollment
WHERE student_id = 4
ORDER BY enrollment_date;
