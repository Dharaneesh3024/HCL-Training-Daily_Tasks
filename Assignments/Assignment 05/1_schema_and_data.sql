DROP DATABASE IF EXISTS college_db;
CREATE DATABASE college_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE college_db;

CREATE TABLE student (
    student_id    INT          NOT NULL AUTO_INCREMENT,
    student_name  VARCHAR(80)  NOT NULL,
    department    VARCHAR(30)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    city          VARCHAR(40)  NOT NULL,
    cgpa          DECIMAL(3,2) NOT NULL,
    PRIMARY KEY (student_id),
    CONSTRAINT uq_student_email UNIQUE (email),
    CONSTRAINT chk_student_cgpa CHECK (cgpa BETWEEN 0 AND 10)
) ENGINE = InnoDB;

CREATE TABLE course (
    course_id    INT          NOT NULL AUTO_INCREMENT,
    course_name  VARCHAR(80)  NOT NULL,
    department   VARCHAR(30)  NOT NULL,
    credits      INT          NOT NULL,
    PRIMARY KEY (course_id),
    CONSTRAINT uq_course_name UNIQUE (course_name),
    CONSTRAINT chk_course_credits CHECK (credits BETWEEN 1 AND 6)
) ENGINE = InnoDB;

CREATE TABLE enrollment (
    enrollment_id    INT  NOT NULL AUTO_INCREMENT,
    student_id       INT  NOT NULL,
    course_id        INT  NOT NULL,
    enrollment_date  DATE NOT NULL,
    marks            INT  NULL,
    PRIMARY KEY (enrollment_id),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT chk_enrollment_marks CHECK (marks IS NULL OR marks BETWEEN 0 AND 100),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES student (student_id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES course (course_id)
) ENGINE = InnoDB;

INSERT INTO student (student_id, student_name, department, email, city, cgpa) VALUES
(1, 'Arun Kumar', 'CSE', 'arun.kumar@college.edu', 'Chennai', 8.70),
(2, 'Divya Nair', 'IT', 'divya.nair@college.edu', 'Coimbatore', 8.10),
(3, 'Karthik S', 'ECE', 'karthik.s@college.edu', 'Madurai', 7.20),
(4, 'Meena Lakshmi', 'CSE', 'meena.lakshmi@college.edu', 'Chennai', 9.30),
(5, 'Ravi Shankar', 'MECH', 'ravi.shankar@college.edu', 'Salem', 6.40),
(6, 'Sneha Iyer', 'IT', 'sneha.iyer@college.edu', 'Chennai', 8.90),
(7, 'Vikram Singh', 'ECE', 'vikram.singh@college.edu', 'Bengaluru', 7.80),
(8, 'Priya Dharshini', 'CSE', 'priya.dharshini@college.edu', 'Coimbatore', 8.40),
(9, 'Naveen Raj', 'MECH', 'naveen.raj@college.edu', 'Trichy', 6.90),
(10, 'Anitha Ravi', 'IT', 'anitha.ravi@college.edu', 'Madurai', 9.10),
(11, 'Rahul Dev', 'ECE', 'rahul.dev@college.edu', 'Salem', 7.50),
(12, 'Deepa Rani', 'CSE', 'deepa.rani@college.edu', 'Trichy', 8.00);

INSERT INTO course (course_id, course_name, department, credits) VALUES
(101, 'Database Management Systems', 'CSE', 4),
(102, 'Object Oriented Programming', 'CSE', 4),
(103, 'Data Structures', 'CSE', 3),
(104, 'Digital Electronics', 'ECE', 3),
(105, 'Thermodynamics', 'MECH', 2),
(106, 'Cloud Computing', 'IT', 3);

INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, marks) VALUES
(1, 1, 101, '2025-06-20', 86),
(2, 1, 102, '2025-06-20', 91),
(3, 2, 101, '2025-06-21', 78),
(4, 2, 106, '2025-06-21', 84),
(5, 3, 104, '2025-06-22', 69),
(6, 4, 101, '2025-06-20', 94),
(7, 4, 102, '2025-06-20', 89),
(8, 4, 103, '2025-06-23', 92),
(9, 5, 105, '2025-06-24', 58),
(10, 6, 101, '2025-06-21', 88),
(11, 6, 106, '2025-06-22', 90),
(12, 7, 104, '2025-06-22', 74),
(13, 8, 102, '2025-06-23', 81),
(14, 8, 103, '2025-06-23', 85),
(15, 9, 105, '2025-06-24', 62),
(16, 10, 101, '2025-06-25', 93),
(17, 10, 106, '2025-06-25', NULL),
(18, 3, 103, '2025-06-26', 66),
(19, 7, 101, '2025-06-26', NULL),
(20, 2, 102, '2025-06-27', 80);
