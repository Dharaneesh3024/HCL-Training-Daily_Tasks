USE car_rental_db;

-- 1. Vehicles at Chennai (1) and Madurai (3) branches
SELECT vehicle_id, branch_id, model, daily_rate
FROM vehicle
WHERE branch_id IN (1, 3)
ORDER BY branch_id, daily_rate;

-- 2. Vehicles priced between 2000 and 3000 per day
SELECT vehicle_id, model, daily_rate
FROM vehicle
WHERE daily_rate BETWEEN 2000 AND 3000
ORDER BY daily_rate DESC, model;

-- 3. Hyundai vehicles
SELECT vehicle_id, plate, model, daily_rate
FROM vehicle
WHERE model LIKE 'Hyundai%';

-- 4. The five most expensive vehicles
SELECT vehicle_id, model, daily_rate
FROM vehicle
ORDER BY daily_rate DESC, vehicle_id
LIMIT 5;

-- 5. Vehicles that are switched off
SELECT vehicle_id, plate, model
FROM vehicle
WHERE is_active = FALSE;

-- 6. Customers whose name ends with Kumar
SELECT customer_id, name, email
FROM customer
WHERE name LIKE '% Kumar';

-- 7. Licences expiring before 30 June 2027, soonest first
SELECT licence_id, customer_id, licence_number, expiry_date
FROM driving_licence
WHERE expiry_date < '2027-06-30'
ORDER BY expiry_date;

-- 8. Active and confirmed bookings in start date order
SELECT booking_id, customer_id, vehicle_id, start_date, end_date, status
FROM booking
WHERE status IN ('ACTIVE', 'CONFIRMED')
ORDER BY start_date;

-- 9. Bookings starting between 1 and 31 December 2026
SELECT booking_id, vehicle_id, start_date, end_date, rental_amount
FROM booking
WHERE start_date BETWEEN '2026-12-01' AND '2026-12-31'
ORDER BY start_date;

-- 10. The five biggest completed bookings
SELECT booking_id, vehicle_id, rental_amount
FROM booking
WHERE status = 'COMPLETED'
ORDER BY rental_amount DESC
LIMIT 5;

-- 11. Returns with no inspection notes
SELECT return_id, booking_id, returned_at
FROM vehicle_return
WHERE inspection_notes IS NULL;

-- 12. Returns with half a tank or less
SELECT return_id, booking_id, fuel_percent
FROM vehicle_return
WHERE fuel_percent <= 50
ORDER BY fuel_percent;

-- 13. Damage and cleaning charges above 500
SELECT charge_id, booking_id, charge_type, amount
FROM extra_charge
WHERE charge_type IN ('DAMAGE', 'CLEANING') AND amount > 500
ORDER BY amount DESC;

-- 14. Maintenance blocks overlapping 28 December 2026 to 5 January 2027
SELECT block_id, vehicle_id, from_date, to_date, reason
FROM maintenance_block
WHERE from_date < '2027-01-05' AND to_date > '2026-12-28';

-- 15. Vehicles free for 12 to 20 December 2026
SELECT vehicle_id, model, daily_rate
FROM vehicle
WHERE is_active = TRUE
  AND vehicle_id NOT IN (
      SELECT vehicle_id FROM booking
      WHERE status <> 'CANCELLED' AND start_date < '2026-12-20' AND end_date > '2026-12-12')
  AND vehicle_id NOT IN (
      SELECT vehicle_id FROM maintenance_block
      WHERE from_date < '2026-12-20' AND to_date > '2026-12-12')
ORDER BY daily_rate;

-- Insert, update and delete practice
INSERT INTO customer (name, email, phone) VALUES ('Tarun Kumar', 'tarun.kumar99@mail.com', '9876543210');

INSERT INTO driving_licence (customer_id, licence_number, expiry_date, document_path)
VALUES (LAST_INSERT_ID(), 'TN09202412345678', '2034-05-20', 'uploads/licences/cust_099.pdf');

UPDATE customer SET phone = '9876500000' WHERE email = 'tarun.kumar99@mail.com';

SELECT customer_id, name, phone FROM customer WHERE email = 'tarun.kumar99@mail.com';

DELETE FROM driving_licence WHERE licence_number = 'TN09202412345678';
DELETE FROM customer WHERE email = 'tarun.kumar99@mail.com';

SELECT COUNT(*) AS customers_after_cleanup FROM customer;

-- Block a vehicle for maintenance inside a transaction, then undo it
START TRANSACTION;
INSERT INTO maintenance_block (vehicle_id, from_date, to_date, reason)
VALUES (3, '2027-03-01', '2027-03-04', 'Clutch repair');
SELECT block_id, vehicle_id, from_date, to_date FROM maintenance_block WHERE vehicle_id = 3;
ROLLBACK;

SELECT COUNT(*) AS blocks_after_rollback FROM maintenance_block;

-- Cancel one confirmed booking and keep the change
START TRANSACTION;
UPDATE booking
SET status = 'CANCELLED'
WHERE booking_id = (SELECT booking_id FROM (SELECT MIN(booking_id) AS booking_id FROM booking WHERE status = 'CONFIRMED') AS first_confirmed);
SELECT status, COUNT(*) AS bookings FROM booking GROUP BY status ORDER BY status;
COMMIT;

-- Update without WHERE, tried on a copy and rolled back
CREATE TABLE vehicle_backup AS SELECT * FROM vehicle;

START TRANSACTION;
UPDATE vehicle_backup SET daily_rate = 1;
SELECT COUNT(*) AS vehicles_at_rate_1 FROM vehicle_backup WHERE daily_rate = 1;
ROLLBACK;

SELECT COUNT(*) AS vehicles_at_rate_1_after_rollback FROM vehicle_backup WHERE daily_rate = 1;

DROP TABLE vehicle_backup;
