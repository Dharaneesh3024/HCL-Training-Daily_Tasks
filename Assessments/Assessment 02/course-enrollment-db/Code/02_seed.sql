USE course_enrollment_db;

INSERT INTO student (student_id, student_name, department, email, admission_date) VALUES
(1, 'Arun Kumar', 'CSE', 'arun.kumar@college.edu', '2023-06-12'),
(2, 'Divya Nair', 'IT', 'divya.nair@college.edu', '2023-06-12'),
(3, 'Karthik S', 'ECE', 'karthik.s@college.edu', '2022-07-01'),
(4, 'Meena Lakshmi', 'CSE', 'meena.lakshmi@college.edu', '2024-06-10'),
(5, 'Ravi Shankar', 'MECH', 'ravi.shankar@college.edu', '2022-07-01'),
(6, 'Sneha Iyer', 'IT', 'sneha.iyer@college.edu', '2023-06-15'),
(7, 'Vikram Singh', 'ECE', 'vikram.singh@college.edu', '2024-06-10'),
(8, 'Priya Dharshini', 'CSE', 'priya.dharshini@college.edu', '2022-07-04'),
(9, 'Naveen Raj', 'MECH', 'naveen.raj@college.edu', '2024-06-20'),
(10, 'Anitha Ravi', 'IT', 'anitha.ravi@college.edu', '2023-06-12'),
(11, 'Rahul Dev', 'ECE', 'rahul.dev@college.edu', '2025-06-09'),
(12, 'Deepa Rani', 'CSE', 'deepa.rani@college.edu', '2025-06-09');

INSERT INTO course (course_id, course_name, category, course_fee) VALUES
(101, 'Java Full Stack Development', 'Programming', 18000.00),
(102, 'Python for Data Science', 'Data Science', 15000.00),
(103, 'SQL and Database Design', 'Database', 6000.00),
(104, 'Cloud Computing Essentials', 'Cloud', 22000.00),
(105, 'Responsive Web Design', 'Design', 4500.00);

INSERT INTO enrollment (enrollment_id, student_id, course_id, enrollment_date, status) VALUES
(1, 1, 101, '2025-01-10', 'COMPLETED'),
(2, 1, 103, '2025-02-05', 'ENROLLED'),
(3, 2, 101, '2025-01-12', 'COMPLETED'),
(4, 2, 102, '2025-02-10', 'ENROLLED'),
(5, 3, 103, '2025-01-20', 'ENROLLED'),
(6, 4, 101, '2025-02-01', 'ENROLLED'),
(7, 4, 102, '2025-02-15', 'ENROLLED'),
(8, 4, 104, '2025-03-01', 'ENROLLED'),
(9, 5, 105, '2025-01-25', 'DROPPED'),
(10, 6, 101, '2025-02-03', 'ENROLLED'),
(11, 6, 103, '2025-02-20', 'COMPLETED'),
(12, 7, 104, '2025-03-05', 'ENROLLED'),
(13, 8, 102, '2025-01-18', 'COMPLETED'),
(14, 8, 101, '2025-02-12', 'ENROLLED'),
(15, 9, 105, '2025-03-10', 'ENROLLED'),
(16, 10, 102, '2025-02-22', 'ENROLLED'),
(17, 10, 103, '2025-03-02', 'ENROLLED'),
(18, 3, 102, '2025-03-12', 'ENROLLED');

INSERT INTO payment (payment_id, enrollment_id, amount, payment_date, payment_status) VALUES
(1, 1, 18000.00, '2025-01-11', 'SUCCESS'),
(2, 2, 6000.00, '2025-02-06', 'SUCCESS'),
(3, 3, 18000.00, '2025-01-13', 'SUCCESS'),
(4, 4, 15000.00, '2025-02-11', 'PENDING'),
(5, 5, 6000.00, '2025-01-21', 'SUCCESS'),
(6, 6, 18000.00, '2025-02-02', 'SUCCESS'),
(7, 7, 15000.00, '2025-02-16', 'SUCCESS'),
(8, 8, 22000.00, '2025-03-02', 'PENDING'),
(9, 9, 4500.00, '2025-01-26', 'FAILED'),
(10, 10, 18000.00, '2025-02-04', 'SUCCESS'),
(11, 11, 6000.00, '2025-02-21', 'SUCCESS'),
(12, 12, 22000.00, '2025-03-06', 'SUCCESS'),
(13, 13, 15000.00, '2025-01-19', 'SUCCESS'),
(14, 14, 18000.00, '2025-02-13', 'PENDING'),
(15, 15, 4500.00, '2025-03-11', 'SUCCESS'),
(16, 16, 15000.00, '2025-02-23', 'SUCCESS'),
(17, 17, 6000.00, '2025-03-03', 'SUCCESS'),
(18, 18, 15000.00, '2025-03-13', 'PENDING');
