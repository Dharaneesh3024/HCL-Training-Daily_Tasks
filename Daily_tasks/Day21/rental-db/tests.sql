USE car_rental_db;

SELECT 'CHECK: booking ends before it starts' AS test;
INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, status, rental_amount) VALUES (1, 1, '2027-02-10', '2027-02-05', 'CONFIRMED', 5000);

SELECT 'CHECK: invalid booking status' AS test;
INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, status, rental_amount) VALUES (1, 1, '2027-02-10', '2027-02-12', 'PENDING', 5000);

SELECT 'CHECK: negative rental amount' AS test;
INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, status, rental_amount) VALUES (1, 1, '2027-02-10', '2027-02-12', 'CONFIRMED', -100);

SELECT 'CHECK: vehicle daily rate of zero' AS test;
INSERT INTO vehicle (branch_id, plate, model, daily_rate) VALUES (1, 'TN01ZZ0001', 'Test Car', 0);

SELECT 'UNIQUE: duplicate number plate' AS test;
INSERT INTO vehicle (branch_id, plate, model, daily_rate) SELECT branch_id, plate, 'Copy', 1000 FROM vehicle LIMIT 1;

SELECT 'CHECK: phone number that is not 10 digits' AS test;
INSERT INTO customer (name, email, phone) VALUES ('Test User', 'test.user@mail.com', '12345');

SELECT 'CHECK: malformed email' AS test;
INSERT INTO customer (name, email, phone) VALUES ('Test User', 'test.user.mail.com', '9876543210');

SELECT 'UNIQUE: second licence for the same customer' AS test;
INSERT INTO driving_licence (customer_id, licence_number, expiry_date, document_path) VALUES (1, 'TN-NEW-0001', '2030-01-01', 'docs/new.pdf');

SELECT 'CHECK: fuel above 100 percent at pickup' AS test;
INSERT INTO pickup (booking_id, staff_id, picked_up_at, odometer_km, fuel_percent) VALUES (24, 1, NOW(), 1000, 150);

SELECT 'CHECK: unknown extra charge type' AS test;
INSERT INTO extra_charge (booking_id, charge_type, amount) VALUES (1, 'PARTY', 500);

SELECT 'FOREIGN KEY: booking for a vehicle that does not exist' AS test;
INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, status, rental_amount) VALUES (1, 9999, '2027-02-10', '2027-02-12', 'CONFIRMED', 5000);

SELECT 'DEFAULT: booking inserted without a status' AS test;
START TRANSACTION;
INSERT INTO booking (customer_id, vehicle_id, start_date, end_date, rental_amount) VALUES (1, 1, '2027-03-01', '2027-03-03', 4800);
SELECT booking_id, status FROM booking ORDER BY booking_id DESC LIMIT 1;
ROLLBACK;

SELECT 'RESTRICT: delete a customer who has bookings' AS test;
DELETE FROM customer WHERE customer_id = (SELECT customer_id FROM booking LIMIT 1);

SELECT 'RESTRICT: delete a vehicle that has bookings' AS test;
DELETE FROM vehicle WHERE vehicle_id = (SELECT vehicle_id FROM booking LIMIT 1);

SELECT 'CASCADE: delete a booking, its pickup, return and extra charges go with it' AS test;
START TRANSACTION;
SET @bid = (SELECT b.booking_id FROM booking b
            JOIN vehicle_return r ON r.booking_id = b.booking_id
            JOIN extra_charge e ON e.booking_id = b.booking_id LIMIT 1);
SELECT (SELECT COUNT(*) FROM pickup WHERE booking_id = @bid) AS pickups,
       (SELECT COUNT(*) FROM vehicle_return WHERE booking_id = @bid) AS returns_,
       (SELECT COUNT(*) FROM extra_charge WHERE booking_id = @bid) AS charges;
DELETE FROM booking WHERE booking_id = @bid;
SELECT (SELECT COUNT(*) FROM pickup WHERE booking_id = @bid) AS pickups,
       (SELECT COUNT(*) FROM vehicle_return WHERE booking_id = @bid) AS returns_,
       (SELECT COUNT(*) FROM extra_charge WHERE booking_id = @bid) AS charges;
ROLLBACK;

SELECT 'CASCADE: delete a customer with no bookings, the licence goes too' AS test;
START TRANSACTION;
SET @cid = (SELECT c.customer_id FROM customer c LEFT JOIN booking b ON b.customer_id = c.customer_id WHERE b.booking_id IS NULL LIMIT 1);
SELECT COUNT(*) AS licences_before FROM driving_licence WHERE customer_id = @cid;
DELETE FROM customer WHERE customer_id = @cid;
SELECT COUNT(*) AS licences_after FROM driving_licence WHERE customer_id = @cid;
ROLLBACK;

SELECT 'CASCADE: delete a vehicle with no bookings, its maintenance blocks go too' AS test;
START TRANSACTION;
SET @vid = (SELECT m.vehicle_id FROM maintenance_block m LEFT JOIN booking b ON b.vehicle_id = m.vehicle_id WHERE b.booking_id IS NULL LIMIT 1);
SELECT COUNT(*) AS blocks_before FROM maintenance_block WHERE vehicle_id = @vid;
DELETE FROM vehicle WHERE vehicle_id = @vid;
SELECT COUNT(*) AS blocks_after FROM maintenance_block WHERE vehicle_id = @vid;
ROLLBACK;

SELECT 'VIEW: reporting' AS test;
SELECT booking_id, customer, plate, status, rental_amount, extra_charges, total_billed
FROM v_booking_report
ORDER BY total_billed DESC LIMIT 5;
