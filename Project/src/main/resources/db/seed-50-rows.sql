-- Populates 50 rows in EACH table (`users`, `branch`, `car`, `customer`, `maintenance`, `rental`)
-- Standard MySQL 8.0+ script. All seeded user accounts use password: password123

USE car_rental;

-- 1. Clean existing rows in foreign-key-safe order
DELETE FROM rental;
DELETE FROM maintenance;
DELETE FROM car;
DELETE FROM customer;
DELETE FROM branch;
DELETE FROM users;

ALTER TABLE rental AUTO_INCREMENT = 1;
ALTER TABLE maintenance AUTO_INCREMENT = 1;
ALTER TABLE customer AUTO_INCREMENT = 1;
ALTER TABLE branch AUTO_INCREMENT = 1;
ALTER TABLE users AUTO_INCREMENT = 1;

-- 2. Seed 50 Users (1-2 ADMIN, 3-7 STAFF, 8-50 CUSTOMER)
INSERT INTO users (id, name, email, password, role)
SELECT
    n,
    CONCAT(
        CASE WHEN n <= 2 THEN 'Admin ' WHEN n <= 7 THEN 'Staff ' ELSE 'Customer ' END,
        'User ', n
    ),
    CONCAT('user', n, '@carrental.com'),
    '$2a$10$zUUiw/UrKhJRWN7Gu7Uom.bAekpnd1E1S9NnOBvlMnYZMXY9s0gjO',
    CASE WHEN n <= 2 THEN 'ADMIN' WHEN n <= 7 THEN 'STAFF' ELSE 'CUSTOMER' END
FROM (
    WITH RECURSIVE seq AS (
        SELECT 1 AS n
        UNION ALL
        SELECT n + 1 FROM seq WHERE n < 50
    )
    SELECT n FROM seq
) t;

-- 3. Seed 50 Branches
INSERT INTO branch (id, name, address, city, phone)
SELECT
    n,
    CONCAT(
        ELT(((n - 1) % 5) + 1, 'Central Hub', 'Airport Terminal', 'Tech Park', 'Railway Station', 'Metro Plaza'),
        ' ', n
    ),
    CONCAT(
        100 + n, ' ',
        ELT(((n - 1) % 5) + 1, 'MG Road', 'Outer Ring Road', 'Park Street', 'Station Road', 'Linking Road')
    ),
    ELT(((n - 1) % 6) + 1, 'Bengaluru', 'Mumbai', 'Delhi', 'Hyderabad', 'Chennai', 'Pune'),
    CONCAT('080-4111', LPAD(n, 4, '0'))
FROM (
    WITH RECURSIVE seq AS (
        SELECT 1 AS n
        UNION ALL
        SELECT n + 1 FROM seq WHERE n < 50
    )
    SELECT n FROM seq
) t;

-- 4. Seed 50 Cars (distributed across branches 1..50)
INSERT INTO car (id, brand, model, price_per_day, available, branch_id)
SELECT
    n,
    ELT(((n - 1) % 6) + 1, 'Toyota', 'Honda', 'Hyundai', 'Maruti', 'Mahindra', 'Kia'),
    ELT(((n - 1) % 6) + 1, 'Camry', 'City', 'Creta', 'Swift', 'XUV700', 'Seltos'),
    1500.00 + ((n % 6) * 500.00),
    IF(n % 10 = 0, b'0', b'1'),
    n
FROM (
    WITH RECURSIVE seq AS (
        SELECT 1 AS n
        UNION ALL
        SELECT n + 1 FROM seq WHERE n < 50
    )
    SELECT n FROM seq
) t;

-- 5. Seed 50 Customers (mix of VERIFIED, PENDING, and REJECTED licences)
INSERT INTO customer (
    id, name, email, phone, license_number, license_expiry_date,
    license_verification_status, license_document_path, license_verification_notes,
    license_verified_at, license_verified_by
)
SELECT
    n,
    CONCAT(
        ELT(((n - 1) % 6) + 1, 'Aarav', 'Priya', 'Rohan', 'Sneha', 'Vikram', 'Ananya'),
        ' ',
        ELT(((n - 1) % 5) + 1, 'Sharma', 'Patel', 'Nair', 'Reddy', 'Verma'),
        ' ', n
    ),
    CONCAT('user', IF(n <= 43, n + 7, n), '@carrental.com'),
    CONCAT('98765', LPAD(n, 5, '0')),
    CONCAT('KA01-2024', LPAD(n, 7, '0')),
    IF(n % 10 = 0, DATE_SUB('2026-12-01', INTERVAL n DAY), DATE_ADD('2028-01-01', INTERVAL n * 10 DAY)),
    CASE
        WHEN n % 10 = 0 THEN 'REJECTED'
        WHEN n % 5 = 0 THEN 'PENDING'
        ELSE 'VERIFIED'
    END,
    CONCAT('uploads/licenses/customer-', n, '.pdf'),
    CASE
        WHEN n % 10 = 0 THEN 'Expired driving licence'
        WHEN n % 5 = 0 THEN NULL
        ELSE 'Verified against original DL'
    END,
    CASE WHEN n % 5 = 0 THEN NULL ELSE '2026-12-01 10:00:00' END,
    CASE WHEN n % 5 = 0 THEN NULL ELSE 'user3@carrental.com' END
FROM (
    WITH RECURSIVE seq AS (
        SELECT 1 AS n
        UNION ALL
        SELECT n + 1 FROM seq WHERE n < 50
    )
    SELECT n FROM seq
) t;

-- 6. Seed 50 Maintenance Records
INSERT INTO maintenance (id, car_id, start_date, end_date, description)
SELECT
    n,
    n,
    DATE_ADD('2027-01-05', INTERVAL (n - 1) * 2 DAY),
    DATE_ADD('2027-01-07', INTERVAL (n - 1) * 2 DAY),
    ELT(((n - 1) % 5) + 1,
        'Routine 10,000 km servicing',
        'Brake pad inspection and replacement',
        'Tyre rotation and wheel alignment',
        'AC filter and coolant top-up',
        'Battery and electrical check')
FROM (
    WITH RECURSIVE seq AS (
        SELECT 1 AS n
        UNION ALL
        SELECT n + 1 FROM seq WHERE n < 50
    )
    SELECT n FROM seq
) t;

-- 7. Seed 50 Rentals (1-30 RETURNED, 31-45 ACTIVE, 46-50 CANCELLED)
INSERT INTO rental (
    id, customer_id, car_id, start_date, end_date,
    base_amount, late_fee, fuel_charge, damage_charge, extra_charges, total_amount, status,
    pickup_odometer, pickup_fuel_level, pickup_notes, pickup_inspected_by, pickup_inspected_at,
    return_odometer, return_fuel_level, actual_return_date, return_condition, inspection_notes,
    damage_reported, damage_description, return_inspected_by, return_inspected_at
)
SELECT
    n,
    ((n - 1) % 40) + 1,
    n,
    DATE_ADD('2026-11-01', INTERVAL (n - 1) DAY),
    DATE_ADD('2026-11-04', INTERVAL (n - 1) DAY),
    (1500.00 + ((n % 6) * 500.00)) * 3,
    IF(n <= 30 AND n % 3 = 0, (1500.00 + ((n % 6) * 500.00)) * 1.5, 0.00),
    IF(n <= 30 AND n % 4 = 0, 100.00, 0.00),
    IF(n <= 30 AND n % 6 = 0, 500.00, 0.00),
    IF(n <= 30 AND n % 3 = 0, (1500.00 + ((n % 6) * 500.00)) * 1.5, 0.00)
        + IF(n <= 30 AND n % 4 = 0, 100.00, 0.00)
        + IF(n <= 30 AND n % 6 = 0, 500.00, 0.00),
    ((1500.00 + ((n % 6) * 500.00)) * 3)
        + IF(n <= 30 AND n % 3 = 0, (1500.00 + ((n % 6) * 500.00)) * 1.5, 0.00)
        + IF(n <= 30 AND n % 4 = 0, 100.00, 0.00)
        + IF(n <= 30 AND n % 6 = 0, 500.00, 0.00),
    CASE WHEN n <= 30 THEN 'RETURNED' WHEN n <= 45 THEN 'ACTIVE' ELSE 'CANCELLED' END,
    IF(n <= 40, 10000 + n * 150, NULL),
    IF(n <= 40, 90.0, NULL),
    IF(n <= 40, 'Pickup inspection completed', NULL),
    IF(n <= 40, 'user3@carrental.com', NULL),
    IF(n <= 40, CONCAT(DATE_ADD('2026-11-01', INTERVAL (n - 1) DAY), ' 09:00:00'), NULL),
    IF(n <= 30, 10250 + n * 150, NULL),
    IF(n <= 30, IF(n % 4 = 0, 70.0, 90.0), NULL),
    IF(n <= 30, IF(n % 3 = 0, DATE_ADD('2026-11-05', INTERVAL (n - 1) DAY), DATE_ADD('2026-11-04', INTERVAL (n - 1) DAY)), NULL),
    IF(n <= 30, IF(n % 6 = 0, 'GOOD_WITH_MINOR_DAMAGE', 'GOOD'), NULL),
    IF(n <= 30, 'Return inspection completed', NULL),
    IF(n <= 30 AND n % 6 = 0, b'1', b'0'),
    IF(n <= 30 AND n % 6 = 0, 'Minor bumper scratch', NULL),
    IF(n <= 30, 'user3@carrental.com', NULL),
    IF(n <= 30, CONCAT(DATE_ADD('2026-11-04', INTERVAL (n - 1) DAY), ' 18:00:00'), NULL)
FROM (
    WITH RECURSIVE seq AS (
        SELECT 1 AS n
        UNION ALL
        SELECT n + 1 FROM seq WHERE n < 50
    )
    SELECT n FROM seq
) t;
