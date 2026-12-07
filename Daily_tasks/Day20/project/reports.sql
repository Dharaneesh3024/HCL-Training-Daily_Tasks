USE car_rental_db;

-- Report 1. Revenue and bookings per branch (completed and active bookings)
SELECT br.name AS branch, br.city,
       COUNT(b.booking_id) AS bookings,
       SUM(b.rental_amount) AS rental_revenue,
       ROUND(AVG(b.rental_amount), 2) AS avg_booking_value
FROM branch br
INNER JOIN vehicle v ON v.branch_id = br.branch_id
INNER JOIN booking b ON b.vehicle_id = v.vehicle_id
WHERE b.status IN ('COMPLETED', 'ACTIVE')
GROUP BY br.branch_id, br.name, br.city
ORDER BY rental_revenue DESC;

-- Report 2. Extra charges by type, only types collecting more than 500
SELECT ec.charge_type,
       COUNT(*) AS charges,
       SUM(ec.amount) AS total_amount,
       ROUND(AVG(ec.amount), 2) AS avg_amount
FROM extra_charge ec
INNER JOIN booking b ON b.booking_id = ec.booking_id
GROUP BY ec.charge_type
HAVING SUM(ec.amount) > 500
ORDER BY total_amount DESC;

-- Report 3. Vehicles with their booking count and revenue, including vehicles never booked
SELECT v.plate, v.model, br.name AS branch,
       COUNT(b.booking_id) AS bookings,
       COALESCE(SUM(b.rental_amount), 0) AS revenue
FROM vehicle v
INNER JOIN branch br ON br.branch_id = v.branch_id
LEFT JOIN booking b ON b.vehicle_id = v.vehicle_id AND b.status <> 'CANCELLED'
GROUP BY v.vehicle_id, v.plate, v.model, br.name
ORDER BY revenue DESC, v.plate;

-- Report 4. Repeat customers with more than one booking and their total spend
SELECT c.name, c.email,
       COUNT(b.booking_id) AS bookings,
       SUM(b.rental_amount) AS total_rental
FROM customer c
INNER JOIN booking b ON b.customer_id = c.customer_id
WHERE b.status <> 'CANCELLED'
GROUP BY c.customer_id, c.name, c.email
HAVING COUNT(b.booking_id) > 1
ORDER BY total_rental DESC;

-- Report 5. Vehicles off the road for five or more days in total
SELECT v.plate, v.model,
       COUNT(m.block_id) AS blocks,
       SUM(DATEDIFF(m.to_date, m.from_date) + 1) AS days_blocked
FROM vehicle v
INNER JOIN maintenance_block m ON m.vehicle_id = v.vehicle_id
GROUP BY v.vehicle_id, v.plate, v.model
HAVING SUM(DATEDIFF(m.to_date, m.from_date) + 1) >= 5
ORDER BY days_blocked DESC;
