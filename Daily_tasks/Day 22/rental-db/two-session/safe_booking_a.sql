USE car_rental_db;
START TRANSACTION;
SELECT vehicle_id FROM vehicle WHERE vehicle_id = 4 FOR UPDATE;
SELECT COUNT(*) INTO @clashes FROM booking
WHERE vehicle_id = 4 AND status <> 'CANCELLED' AND start_date < '2027-08-15' AND end_date > '2027-08-10';
SELECT @clashes AS clashes_seen_by_a;
INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, status, rental_amount)
VALUES (1, 4, '2027-08-10', '2027-08-15', 'CONFIRMED', 7500);
COMMIT;
