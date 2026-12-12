USE ai_check_db;

CREATE OR REPLACE VIEW draft_q1 AS
SELECT br.branch_name, SUM(b.rental_amount) AS revenue
FROM branch br
JOIN vehicle v ON v.branch_id = br.branch_id
JOIN booking b ON b.vehicle_id = v.vehicle_id
GROUP BY br.branch_name;

CREATE OR REPLACE VIEW draft_q2 AS
SELECT c.customer_name, COUNT(*) AS bookings
FROM customer c
JOIN booking b ON b.customer_id = c.customer_id
GROUP BY c.customer_name
HAVING COUNT(*) > 2;

CREATE OR REPLACE VIEW draft_q3 AS
SELECT v.category, ROUND(AVG(b.rental_amount), 2) AS avg_amount
FROM vehicle v
JOIN booking b ON b.vehicle_id = v.vehicle_id
GROUP BY v.category
HAVING COUNT(*) >= 4;
