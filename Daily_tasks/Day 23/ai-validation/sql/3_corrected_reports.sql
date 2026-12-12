USE ai_check_db;

CREATE OR REPLACE VIEW corrected_q1 AS
SELECT br.branch_name, COALESCE(SUM(b.rental_amount), 0) AS revenue
FROM branch br
LEFT JOIN vehicle v ON v.branch_id = br.branch_id
LEFT JOIN booking b ON b.vehicle_id = v.vehicle_id AND b.status IN ('COMPLETED', 'ACTIVE')
GROUP BY br.branch_id, br.branch_name;

CREATE OR REPLACE VIEW corrected_q2 AS
SELECT c.customer_id, c.customer_name, COUNT(*) AS bookings
FROM customer c
JOIN booking b ON b.customer_id = c.customer_id
WHERE b.status <> 'CANCELLED'
GROUP BY c.customer_id, c.customer_name
HAVING COUNT(*) > 2;

CREATE OR REPLACE VIEW corrected_q3 AS
SELECT v.category, ROUND(AVG(b.rental_amount), 2) AS avg_amount
FROM vehicle v
JOIN booking b ON b.vehicle_id = v.vehicle_id
WHERE b.status = 'COMPLETED'
GROUP BY v.category
HAVING COUNT(*) >= 4;
