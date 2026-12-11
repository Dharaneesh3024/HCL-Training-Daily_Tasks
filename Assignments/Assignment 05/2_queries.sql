USE college_db;

SELECT student_id, student_name, department, cgpa
FROM student
WHERE department = 'CSE' AND cgpa > 8.5;

SELECT student_id, student_name, department
FROM student
WHERE department IN ('IT', 'ECE')
ORDER BY department, student_name;

SELECT student_id, student_name, cgpa
FROM student
WHERE cgpa BETWEEN 7.5 AND 9.0
ORDER BY cgpa DESC;

SELECT student_id, student_name, email
FROM student
WHERE student_name LIKE 'A%';

SELECT s.student_name, s.department, c.course_name, e.enrollment_date, e.marks
FROM student s
INNER JOIN enrollment e ON e.student_id = s.student_id
INNER JOIN course c ON c.course_id = e.course_id
ORDER BY s.student_name, c.course_name;

SELECT s.student_id, s.student_name, s.department, c.course_name
FROM student s
LEFT JOIN enrollment e ON e.student_id = s.student_id
LEFT JOIN course c ON c.course_id = e.course_id
ORDER BY s.student_id, c.course_name;

SELECT c.course_name,
       COUNT(e.enrollment_id) AS students_enrolled,
       ROUND(AVG(e.marks), 2) AS average_marks
FROM course c
INNER JOIN enrollment e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) >= 3
ORDER BY average_marks DESC;
