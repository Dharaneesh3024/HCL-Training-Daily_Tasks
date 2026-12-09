USE car_rental_db;
START TRANSACTION;
SELECT vehicle_id FROM vehicle WHERE vehicle_id = 4 FOR UPDATE;
SELECT COUNT(*) INTO @clashes FROM booking
WHERE vehicle_id = 4 AND status <> 'CANCELLED' AND start_date < '2027-08-16' AND end_date > '2027-08-12';
SELECT @clashes AS clashes_seen_by_b;
ROLLBACK;
SELECT booking_id, customer_id, start_date, end_date FROM booking WHERE vehicle_id = 4 AND start_date >= '2027-08-01';
