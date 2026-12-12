DROP DATABASE IF EXISTS ai_check_db;
CREATE DATABASE ai_check_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_check_db;

CREATE TABLE branch (
    branch_id    INT         NOT NULL AUTO_INCREMENT,
    branch_name  VARCHAR(60) NOT NULL,
    PRIMARY KEY (branch_id)
) ENGINE = InnoDB;

CREATE TABLE customer (
    customer_id    INT          NOT NULL AUTO_INCREMENT,
    customer_name  VARCHAR(60)  NOT NULL,
    email          VARCHAR(100) NOT NULL,
    PRIMARY KEY (customer_id),
    CONSTRAINT uq_customer_email UNIQUE (email)
) ENGINE = InnoDB;

CREATE TABLE vehicle (
    vehicle_id  INT           NOT NULL AUTO_INCREMENT,
    branch_id   INT           NOT NULL,
    plate       VARCHAR(15)   NOT NULL,
    category    VARCHAR(20)   NOT NULL,
    daily_rate  DECIMAL(8,2)  NOT NULL,
    PRIMARY KEY (vehicle_id),
    CONSTRAINT uq_vehicle_plate UNIQUE (plate),
    CONSTRAINT fk_vehicle_branch FOREIGN KEY (branch_id) REFERENCES branch (branch_id)
) ENGINE = InnoDB;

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
    CONSTRAINT chk_booking_status CHECK (status IN ('COMPLETED', 'ACTIVE', 'CANCELLED')),
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
    CONSTRAINT fk_booking_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id)
) ENGINE = InnoDB;

INSERT INTO branch (branch_id, branch_name) VALUES
(1, 'Chennai'), (2, 'Coimbatore'), (3, 'Madurai'), (4, 'Trichy');

INSERT INTO customer (customer_id, customer_name, email) VALUES
(1, 'Arun Kumar', 'arun.kumar.a@mail.com'),
(2, 'Arun Kumar', 'arun.kumar.b@mail.com'),
(3, 'Divya Nair', 'divya.nair@mail.com'),
(4, 'Meena Lakshmi', 'meena.lakshmi@mail.com'),
(5, 'Sneha Iyer', 'sneha.iyer@mail.com'),
(6, 'Karthik S', 'karthik.s@mail.com');

INSERT INTO vehicle (vehicle_id, branch_id, plate, category, daily_rate) VALUES
(1, 1, 'TN01AA1001', 'Hatchback', 1800.00),
(2, 1, 'TN01AA1002', 'Sedan', 2600.00),
(3, 2, 'TN38AA2001', 'SUV', 3000.00),
(4, 2, 'TN38AA2002', 'Hatchback', 1800.00),
(5, 3, 'TN59AA3001', 'Sedan', 2500.00),
(6, 3, 'TN59AA3002', 'SUV', 3100.00),
(7, 4, 'TN45AA4001', 'Sedan', 2400.00);

INSERT INTO booking (booking_id, customer_id, vehicle_id, start_date, end_date, status, rental_amount) VALUES
(1, 1, 1, '2026-01-01', '2026-01-04', 'COMPLETED', 5400.00),
(2, 1, 2, '2026-01-10', '2026-01-12', 'COMPLETED', 5200.00),
(3, 2, 1, '2026-01-20', '2026-01-23', 'COMPLETED', 5400.00),
(4, 2, 3, '2026-02-01', '2026-02-04', 'COMPLETED', 9000.00),
(5, 3, 3, '2026-02-10', '2026-02-13', 'COMPLETED', 9000.00),
(6, 3, 4, '2026-02-15', '2026-02-17', 'ACTIVE', 3600.00),
(7, 3, 5, '2026-03-01', '2026-03-05', 'COMPLETED', 10000.00),
(8, 4, 6, '2026-03-10', '2026-03-13', 'COMPLETED', 9300.00),
(9, 4, 5, '2026-03-20', '2026-03-22', 'CANCELLED', 5000.00),
(10, 4, 2, '2026-04-01', '2026-04-03', 'COMPLETED', 5200.00),
(11, 4, 1, '2026-04-10', '2026-04-12', 'COMPLETED', 3600.00),
(12, 5, 4, '2026-04-15', '2026-04-19', 'COMPLETED', 7200.00),
(13, 5, 6, '2026-04-25', '2026-04-27', 'CANCELLED', 6200.00),
(14, 6, 4, '2026-05-01', '2026-05-02', 'CANCELLED', 1800.00);
