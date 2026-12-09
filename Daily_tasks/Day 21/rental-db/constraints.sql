USE car_rental_db;

ALTER TABLE customer
    ADD CONSTRAINT chk_customer_phone CHECK (phone REGEXP '^[0-9]{10}$'),
    ADD CONSTRAINT chk_customer_email CHECK (email LIKE '%_@_%._%');

ALTER TABLE booking
    MODIFY status VARCHAR(12) NOT NULL DEFAULT 'CONFIRMED',
    ADD CONSTRAINT chk_booking_amount CHECK (rental_amount >= 0);

ALTER TABLE pickup
    ADD CONSTRAINT chk_pickup_odometer CHECK (odometer_km >= 0);

ALTER TABLE vehicle_return
    ADD CONSTRAINT chk_return_odometer CHECK (odometer_km >= 0);

ALTER TABLE extra_charge
    ADD CONSTRAINT chk_charge_type CHECK (charge_type IN ('DAMAGE', 'LATE_FEE', 'FUEL', 'CLEANING', 'TOLL'));

ALTER TABLE driving_licence DROP FOREIGN KEY fk_licence_customer;
ALTER TABLE driving_licence
    ADD CONSTRAINT fk_licence_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id) ON DELETE CASCADE;

ALTER TABLE booking DROP FOREIGN KEY fk_booking_customer, DROP FOREIGN KEY fk_booking_vehicle;
ALTER TABLE booking
    ADD CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_booking_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id) ON DELETE RESTRICT;

ALTER TABLE pickup DROP FOREIGN KEY fk_pickup_booking;
ALTER TABLE pickup
    ADD CONSTRAINT fk_pickup_booking FOREIGN KEY (booking_id) REFERENCES booking (booking_id) ON DELETE CASCADE;

ALTER TABLE vehicle_return DROP FOREIGN KEY fk_return_booking;
ALTER TABLE vehicle_return
    ADD CONSTRAINT fk_return_booking FOREIGN KEY (booking_id) REFERENCES booking (booking_id) ON DELETE CASCADE;

ALTER TABLE extra_charge DROP FOREIGN KEY fk_charge_booking;
ALTER TABLE extra_charge
    ADD CONSTRAINT fk_charge_booking FOREIGN KEY (booking_id) REFERENCES booking (booking_id) ON DELETE CASCADE;

ALTER TABLE maintenance_block DROP FOREIGN KEY fk_block_vehicle;
ALTER TABLE maintenance_block
    ADD CONSTRAINT fk_block_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id) ON DELETE CASCADE;

CREATE INDEX idx_booking_vehicle_dates ON booking (vehicle_id, start_date, end_date);
CREATE INDEX idx_booking_status_start ON booking (status, start_date);

CREATE OR REPLACE VIEW v_booking_report AS
SELECT b.booking_id, c.name AS customer, v.plate, v.model, br.name AS branch,
       b.start_date, b.end_date, b.status, b.rental_amount,
       COALESCE(SUM(ec.amount), 0) AS extra_charges,
       b.rental_amount + COALESCE(SUM(ec.amount), 0) AS total_billed
FROM booking b
INNER JOIN customer c ON c.customer_id = b.customer_id
INNER JOIN vehicle v ON v.vehicle_id = b.vehicle_id
INNER JOIN branch br ON br.branch_id = v.branch_id
LEFT JOIN extra_charge ec ON ec.booking_id = b.booking_id
GROUP BY b.booking_id, c.name, v.plate, v.model, br.name,
         b.start_date, b.end_date, b.status, b.rental_amount;
