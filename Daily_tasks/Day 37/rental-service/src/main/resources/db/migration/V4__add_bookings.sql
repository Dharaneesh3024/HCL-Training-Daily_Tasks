ALTER TABLE vehicle ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE customer (
    customer_id  INT           NOT NULL AUTO_INCREMENT,
    name         VARCHAR(60)   NOT NULL,
    email        VARCHAR(100)  NOT NULL,
    phone        VARCHAR(15)   NOT NULL,
    PRIMARY KEY (customer_id),
    UNIQUE KEY uq_customer_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE booking (
    booking_id     INT           NOT NULL AUTO_INCREMENT,
    customer_id    INT           NOT NULL,
    vehicle_id     INT           NOT NULL,
    start_date     DATE          NOT NULL,
    end_date       DATE          NOT NULL,
    status         VARCHAR(12)   NOT NULL DEFAULT 'CONFIRMED',
    rental_amount  DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (booking_id),
    CONSTRAINT chk_booking_dates CHECK (end_date > start_date),
    CONSTRAINT chk_booking_status CHECK (status IN ('CONFIRMED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
    CONSTRAINT fk_booking_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id),
    INDEX idx_booking_vehicle_dates (vehicle_id, start_date, end_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
