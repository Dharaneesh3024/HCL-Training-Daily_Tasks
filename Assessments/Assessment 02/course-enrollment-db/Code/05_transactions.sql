USE course_enrollment_db;

DROP PROCEDURE IF EXISTS sp_enroll_and_pay;
DELIMITER //
CREATE PROCEDURE sp_enroll_and_pay(IN p_student INT, IN p_course INT, IN p_date DATE)
BEGIN
    DECLARE v_enrollment INT;
    DECLARE v_fee DECIMAL(10,2);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'FAILED, rolled back' AS result;
    END;

    START TRANSACTION;
    SELECT course_fee INTO v_fee FROM course WHERE course_id = p_course FOR UPDATE;
    INSERT INTO enrollment (student_id, course_id, enrollment_date, status)
    VALUES (p_student, p_course, p_date, 'ENROLLED');
    SET v_enrollment = LAST_INSERT_ID();
    INSERT INTO payment (enrollment_id, amount, payment_date, payment_status)
    VALUES (v_enrollment, v_fee, p_date, 'SUCCESS');
    COMMIT;
    SELECT 'COMMITTED' AS result;
END //
DELIMITER ;

SELECT @@autocommit AS autocommit_default;

SELECT 'Before: counts' AS step;
SELECT (SELECT COUNT(*) FROM enrollment) AS enrollments, (SELECT COUNT(*) FROM payment) AS payments;

SELECT 'COMMIT: enrol student 11 in course 103 and record the payment together' AS step;
START TRANSACTION;
INSERT INTO enrollment (student_id, course_id, enrollment_date, status) VALUES (11, 103, '2025-03-20', 'ENROLLED');
INSERT INTO payment (enrollment_id, amount, payment_date, payment_status)
VALUES (LAST_INSERT_ID(), 6000.00, '2025-03-20', 'SUCCESS');
COMMIT;
SELECT (SELECT COUNT(*) FROM enrollment) AS enrollments, (SELECT COUNT(*) FROM payment) AS payments;

SELECT 'ROLLBACK: enrol student 12 in course 101, then cancel before committing' AS step;
START TRANSACTION;
INSERT INTO enrollment (student_id, course_id, enrollment_date, status) VALUES (12, 101, '2025-03-21', 'ENROLLED');
INSERT INTO payment (enrollment_id, amount, payment_date, payment_status)
VALUES (LAST_INSERT_ID(), 18000.00, '2025-03-21', 'SUCCESS');
SELECT (SELECT COUNT(*) FROM enrollment) AS enrollments_inside, (SELECT COUNT(*) FROM payment) AS payments_inside;
ROLLBACK;
SELECT (SELECT COUNT(*) FROM enrollment) AS enrollments, (SELECT COUNT(*) FROM payment) AS payments;

SELECT 'SAVEPOINT: keep the enrollment, undo only the payment' AS step;
START TRANSACTION;
INSERT INTO enrollment (student_id, course_id, enrollment_date, status) VALUES (12, 105, '2025-03-22', 'ENROLLED');
SAVEPOINT after_enrollment;
INSERT INTO payment (enrollment_id, amount, payment_date, payment_status)
VALUES (LAST_INSERT_ID(), 4500.00, '2025-03-22', 'SUCCESS');
ROLLBACK TO SAVEPOINT after_enrollment;
COMMIT;
SELECT e.enrollment_id, e.student_id, e.course_id, p.payment_id
FROM enrollment e LEFT JOIN payment p ON p.enrollment_id = e.enrollment_id
WHERE e.student_id = 12;

SELECT 'Procedure: successful enrolment and payment in one transaction' AS step;
CALL sp_enroll_and_pay(12, 104, '2025-03-25');

SELECT 'Procedure: duplicate enrolment violates UNIQUE, whole transaction rolled back' AS step;
CALL sp_enroll_and_pay(12, 104, '2025-03-26');
SELECT (SELECT COUNT(*) FROM enrollment) AS enrollments, (SELECT COUNT(*) FROM payment) AS payments;
