USE course_enrollment_db;

SELECT 'Students in the CSE department' AS task;
SELECT student_id, student_name, department, email
FROM student
WHERE department = 'CSE'
ORDER BY student_id;

SELECT 'Courses with a fee between 5000 and 20000' AS task;
SELECT course_id, course_name, category, course_fee
FROM course
WHERE course_fee BETWEEN 5000 AND 20000
ORDER BY course_fee;

SELECT 'Students enrolled in more than one course (INNER JOIN)' AS task;
SELECT s.student_id, s.student_name, COUNT(*) AS courses_enrolled,
       GROUP_CONCAT(c.course_name ORDER BY c.course_name SEPARATOR ', ') AS courses
FROM student s
INNER JOIN enrollment e ON e.student_id = s.student_id
INNER JOIN course c ON c.course_id = e.course_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(*) > 1
ORDER BY courses_enrolled DESC, s.student_name;

SELECT 'All students including those without any enrollment (LEFT JOIN)' AS task;
SELECT s.student_id, s.student_name, s.department,
       COUNT(e.enrollment_id) AS courses_enrolled
FROM student s
LEFT JOIN enrollment e ON e.student_id = s.student_id
GROUP BY s.student_id, s.student_name, s.department
ORDER BY s.student_id;

SELECT 'Course-wise enrollment report' AS task;
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollments
FROM course c
LEFT JOIN enrollment e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
ORDER BY enrollments DESC, c.course_id;

SELECT 'Courses with more than three enrollments (HAVING)' AS task;
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollments
FROM course c
INNER JOIN enrollment e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3
ORDER BY enrollments DESC;

SELECT 'Total revenue from successful payments (SUM)' AS task;
SELECT SUM(amount) AS total_revenue
FROM payment
WHERE payment_status = 'SUCCESS';

SELECT 'Students who enrolled but have not completed payment' AS task;
SELECT s.student_id, s.student_name, c.course_name, e.status AS enrollment_status,
       COALESCE(p.payment_status, 'NOT PAID') AS payment_status, c.course_fee AS amount_due
FROM enrollment e
INNER JOIN student s ON s.student_id = e.student_id
INNER JOIN course c ON c.course_id = e.course_id
LEFT JOIN payment p ON p.enrollment_id = e.enrollment_id
WHERE NOT EXISTS (
    SELECT 1 FROM payment paid
    WHERE paid.enrollment_id = e.enrollment_id AND paid.payment_status = 'SUCCESS'
)
ORDER BY s.student_name;

SELECT 'Subquery: courses priced above the average fee' AS task;
SELECT course_name, course_fee
FROM course
WHERE course_fee > (SELECT AVG(course_fee) FROM course)
ORDER BY course_fee DESC;

SELECT 'Subquery: students enrolled in the most popular course' AS task;
SELECT s.student_name, e.status
FROM enrollment e
INNER JOIN student s ON s.student_id = e.student_id
WHERE e.course_id = (
    SELECT course_id FROM enrollment
    GROUP BY course_id
    ORDER BY COUNT(*) DESC, course_id
    LIMIT 1
)
ORDER BY s.student_name;

SELECT 'Subquery: students who have never enrolled' AS task;
SELECT student_id, student_name, department
FROM student
WHERE student_id NOT IN (SELECT student_id FROM enrollment)
ORDER BY student_id;
