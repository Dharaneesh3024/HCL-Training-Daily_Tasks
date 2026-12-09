USE car_rental_db;
START TRANSACTION;
SELECT COUNT(*) INTO @clashes FROM booking
WHERE vehicle_id = 3 AND status <> 'CANCELLED' AND start_date < '2027-08-16' AND end_date > '2027-08-12';
SELECT @clashes AS clashes_seen_by_b;
INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, status, rental_amount)
VALUES (2, 3, '2027-08-12', '2027-08-16', 'CONFIRMED', 6000);
COMMIT;
SELECT booking_id, customer_id, start_date, end_date FROM booking WHERE vehicle_id = 3 AND start_date >= '2027-08-01';
