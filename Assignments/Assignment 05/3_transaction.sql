DROP DATABASE IF EXISTS college_test_db;
CREATE DATABASE college_test_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE college_test_db;

CREATE TABLE student (
    student_id    INT         NOT NULL AUTO_INCREMENT,
    student_name  VARCHAR(80) NOT NULL,
    PRIMARY KEY (student_id)
) ENGINE = InnoDB;

CREATE TABLE course (
    course_id    INT         NOT NULL AUTO_INCREMENT,
    course_name  VARCHAR(80) NOT NULL,
    seats_left   INT         NOT NULL,
    PRIMARY KEY (course_id),
    CONSTRAINT chk_seats_left CHECK (seats_left >= 0)
) ENGINE = InnoDB;

CREATE TABLE enrollment (
    enrollment_id  INT NOT NULL AUTO_INCREMENT,
    student_id     INT NOT NULL,
    course_id      INT NOT NULL,
    PRIMARY KEY (enrollment_id),
    CONSTRAINT uq_test_enrollment UNIQUE (student_id, course_id),
    CONSTRAINT fk_test_student FOREIGN KEY (student_id) REFERENCES student (student_id),
    CONSTRAINT fk_test_course FOREIGN KEY (course_id) REFERENCES course (course_id)
) ENGINE = InnoDB;

INSERT INTO student (student_id, student_name) VALUES (1, 'Arun Kumar'), (2, 'Divya Nair'), (3, 'Karthik S');
INSERT INTO course (course_id, course_name, seats_left) VALUES (101, 'Database Management Systems', 2);

SELECT 'Start' AS step, (SELECT seats_left FROM course WHERE course_id = 101) AS seats_left,
       (SELECT COUNT(*) FROM enrollment) AS enrollments;

START TRANSACTION;
INSERT INTO enrollment (student_id, course_id) VALUES (1, 101);
UPDATE course SET seats_left = seats_left - 1 WHERE course_id = 101;
COMMIT;

SELECT 'After COMMIT' AS step, (SELECT seats_left FROM course WHERE course_id = 101) AS seats_left,
       (SELECT COUNT(*) FROM enrollment) AS enrollments;

START TRANSACTION;
INSERT INTO enrollment (student_id, course_id) VALUES (2, 101);
UPDATE course SET seats_left = seats_left - 1 WHERE course_id = 101;
SELECT 'Inside open transaction' AS step, (SELECT seats_left FROM course WHERE course_id = 101) AS seats_left,
       (SELECT COUNT(*) FROM enrollment) AS enrollments;
ROLLBACK;

SELECT 'After ROLLBACK' AS step, (SELECT seats_left FROM course WHERE course_id = 101) AS seats_left,
       (SELECT COUNT(*) FROM enrollment) AS enrollments;

SELECT e.enrollment_id, s.student_name, c.course_name
FROM enrollment e
INNER JOIN student s ON s.student_id = e.student_id
INNER JOIN course c ON c.course_id = e.course_id;
