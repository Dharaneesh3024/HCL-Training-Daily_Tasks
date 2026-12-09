DROP DATABASE IF EXISTS car_rental_db;
CREATE DATABASE car_rental_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE car_rental_db;

CREATE TABLE branch (
    branch_id  INT          NOT NULL AUTO_INCREMENT,
    name       VARCHAR(60)  NOT NULL,
    city       VARCHAR(40)  NOT NULL,
    address    VARCHAR(120) NOT NULL,
    PRIMARY KEY (branch_id),
    UNIQUE KEY uq_branch_name (name)
);

CREATE TABLE staff (
    staff_id   INT          NOT NULL AUTO_INCREMENT,
    branch_id  INT          NOT NULL,
    name       VARCHAR(60)  NOT NULL,
    role       VARCHAR(20)  NOT NULL,
    PRIMARY KEY (staff_id),
    CONSTRAINT fk_staff_branch FOREIGN KEY (branch_id) REFERENCES branch (branch_id)
);

CREATE TABLE vehicle (
    vehicle_id  INT           NOT NULL AUTO_INCREMENT,
    branch_id   INT           NOT NULL,
    plate       VARCHAR(15)   NOT NULL,
    model       VARCHAR(50)   NOT NULL,
    daily_rate  DECIMAL(8,2)  NOT NULL,
    is_active   BOOLEAN       NOT NULL DEFAULT TRUE,
    PRIMARY KEY (vehicle_id),
    UNIQUE KEY uq_vehicle_plate (plate),
    CONSTRAINT chk_vehicle_rate CHECK (daily_rate > 0),
    CONSTRAINT fk_vehicle_branch FOREIGN KEY (branch_id) REFERENCES branch (branch_id)
);

CREATE TABLE customer (
    customer_id  INT           NOT NULL AUTO_INCREMENT,
    name         VARCHAR(60)   NOT NULL,
    email        VARCHAR(100)  NOT NULL,
    phone        VARCHAR(15)   NOT NULL,
    PRIMARY KEY (customer_id),
    UNIQUE KEY uq_customer_email (email)
);

CREATE TABLE driving_licence (
    licence_id      INT           NOT NULL AUTO_INCREMENT,
    customer_id     INT           NOT NULL,
    licence_number  VARCHAR(25)   NOT NULL,
    expiry_date     DATE          NOT NULL,
    document_path   VARCHAR(200)  NOT NULL,
    PRIMARY KEY (licence_id),
    UNIQUE KEY uq_licence_customer (customer_id),
    UNIQUE KEY uq_licence_number (licence_number),
    CONSTRAINT fk_licence_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id)
);

CREATE TABLE booking (
    booking_id     INT           NOT NULL AUTO_INCREMENT,
    customer_id    INT           NOT NULL,
    vehicle_id     INT           NOT NULL,
    start_date     DATE          NOT NULL,
    end_date       DATE          NOT NULL,
    status         VARCHAR(12)   NOT NULL,
    rental_amount  DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (booking_id),
    CONSTRAINT chk_booking_dates CHECK (end_date > start_date),
    CONSTRAINT chk_booking_status CHECK (status IN ('CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
    CONSTRAINT fk_booking_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id)
);

CREATE TABLE pickup (
    pickup_id      INT       NOT NULL AUTO_INCREMENT,
    booking_id     INT       NOT NULL,
    staff_id       INT       NOT NULL,
    picked_up_at   DATETIME  NOT NULL,
    odometer_km    INT       NOT NULL,
    fuel_percent   INT       NOT NULL,
    PRIMARY KEY (pickup_id),
    UNIQUE KEY uq_pickup_booking (booking_id),
    CONSTRAINT chk_pickup_fuel CHECK (fuel_percent BETWEEN 0 AND 100),
    CONSTRAINT fk_pickup_booking FOREIGN KEY (booking_id) REFERENCES booking (booking_id),
    CONSTRAINT fk_pickup_staff FOREIGN KEY (staff_id) REFERENCES staff (staff_id)
);

CREATE TABLE vehicle_return (
    return_id         INT           NOT NULL AUTO_INCREMENT,
    booking_id        INT           NOT NULL,
    staff_id          INT           NOT NULL,
    returned_at       DATETIME      NOT NULL,
    odometer_km       INT           NOT NULL,
    fuel_percent      INT           NOT NULL,
    inspection_notes  VARCHAR(200)  NULL,
    PRIMARY KEY (return_id),
    UNIQUE KEY uq_return_booking (booking_id),
    CONSTRAINT chk_return_fuel CHECK (fuel_percent BETWEEN 0 AND 100),
    CONSTRAINT fk_return_booking FOREIGN KEY (booking_id) REFERENCES booking (booking_id),
    CONSTRAINT fk_return_staff FOREIGN KEY (staff_id) REFERENCES staff (staff_id)
);

CREATE TABLE extra_charge (
    charge_id    INT            NOT NULL AUTO_INCREMENT,
    booking_id   INT            NOT NULL,
    charge_type  VARCHAR(20)    NOT NULL,
    amount       DECIMAL(8,2)   NOT NULL,
    PRIMARY KEY (charge_id),
    CONSTRAINT chk_charge_amount CHECK (amount > 0),
    CONSTRAINT fk_charge_booking FOREIGN KEY (booking_id) REFERENCES booking (booking_id)
);

CREATE TABLE maintenance_block (
    block_id    INT           NOT NULL AUTO_INCREMENT,
    vehicle_id  INT           NOT NULL,
    from_date   DATE          NOT NULL,
    to_date     DATE          NOT NULL,
    reason      VARCHAR(100)  NOT NULL,
    PRIMARY KEY (block_id),
    CONSTRAINT chk_block_dates CHECK (to_date > from_date),
    CONSTRAINT fk_block_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id)
);
