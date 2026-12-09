USE car_rental_db;

SELECT 'Availability check for one vehicle, with the composite index' AS step;
EXPLAIN SELECT booking_id FROM booking
WHERE vehicle_id = 3 AND start_date < '2026-12-31' AND end_date > '2026-12-01';

SELECT 'Same query ignoring the index' AS step;
EXPLAIN SELECT booking_id FROM booking IGNORE INDEX (idx_booking_vehicle_dates)
WHERE vehicle_id = 3 AND start_date < '2026-12-31' AND end_date > '2026-12-01';

SELECT 'Active bookings starting in a window, with the status index' AS step;
EXPLAIN SELECT booking_id FROM booking
WHERE status = 'ACTIVE' AND start_date >= '2026-01-01';

SELECT 'Same query ignoring the index' AS step;
EXPLAIN SELECT booking_id FROM booking IGNORE INDEX (idx_booking_status_start)
WHERE status = 'ACTIVE' AND start_date >= '2026-01-01';
