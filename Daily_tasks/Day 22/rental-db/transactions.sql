USE car_rental_db;

DROP PROCEDURE IF EXISTS sp_create_booking;
DELIMITER //
CREATE PROCEDURE sp_create_booking(
    IN  p_customer_id INT,
    IN  p_vehicle_id  INT,
    IN  p_start_date  DATE,
    IN  p_end_date    DATE,
    OUT p_booking_id  INT,
    OUT p_message     VARCHAR(80)
)
BEGIN
    DECLARE v_rate DECIMAL(8,2);
    DECLARE v_active BOOLEAN;
    DECLARE v_clashes INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_booking_id = NULL;
        SET p_message = 'FAILED, rolled back';
    END;

    START TRANSACTION;

    SELECT daily_rate, is_active INTO v_rate, v_active
    FROM vehicle WHERE vehicle_id = p_vehicle_id FOR UPDATE;

    SELECT COUNT(*) INTO v_clashes FROM (
        SELECT booking_id FROM booking
        WHERE vehicle_id = p_vehicle_id AND status <> 'CANCELLED'
          AND start_date < p_end_date AND end_date > p_start_date
        UNION ALL
        SELECT block_id FROM maintenance_block
        WHERE vehicle_id = p_vehicle_id
          AND from_date < p_end_date AND to_date > p_start_date
    ) clashes;

    IF v_active = FALSE THEN
        ROLLBACK;
        SET p_booking_id = NULL;
        SET p_message = 'REJECTED, vehicle is not active';
    ELSEIF v_clashes > 0 THEN
        ROLLBACK;
        SET p_booking_id = NULL;
        SET p_message = 'REJECTED, vehicle not available for these dates';
    ELSE
        INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, status, rental_amount)
        VALUES (p_customer_id, p_vehicle_id, p_start_date, p_end_date, 'CONFIRMED',
                v_rate * DATEDIFF(p_end_date, p_start_date));
        SET p_booking_id = LAST_INSERT_ID();
        COMMIT;
        SET p_message = 'COMMITTED';
    END IF;
END //
DELIMITER ;

SELECT COUNT(*) AS bookings_before FROM booking;

SELECT 'Free dates: booking is committed' AS step;
CALL sp_create_booking(1, 1, '2027-06-10', '2027-06-15', @id, @msg);
SELECT @id AS booking_id, @msg AS result;

SELECT 'Same vehicle, overlapping dates: rejected and rolled back' AS step;
CALL sp_create_booking(2, 1, '2027-06-12', '2027-06-18', @id, @msg);
SELECT @id AS booking_id, @msg AS result;

SELECT 'Dates inside a maintenance block: rejected' AS step;
CALL sp_create_booking(2, (SELECT vehicle_id FROM maintenance_block LIMIT 1),
    (SELECT from_date FROM maintenance_block LIMIT 1),
    (SELECT to_date FROM maintenance_block LIMIT 1), @id, @msg);
SELECT @id AS booking_id, @msg AS result;

SELECT 'Forced failure: end date before start date, rolled back by the handler' AS step;
CALL sp_create_booking(2, 2, '2027-07-10', '2027-07-05', @id, @msg);
SELECT @id AS booking_id, @msg AS result;

SELECT COUNT(*) AS bookings_after FROM booking;
SELECT booking_id, customer_id, vehicle_id, start_date, end_date, status, rental_amount
FROM booking WHERE start_date >= '2027-06-01' ORDER BY booking_id;
