CREATE TABLE branch (
    branch_id  INT          NOT NULL AUTO_INCREMENT,
    name       VARCHAR(60)  NOT NULL,
    city       VARCHAR(40)  NOT NULL,
    address    VARCHAR(120) NOT NULL,
    PRIMARY KEY (branch_id),
    UNIQUE KEY uq_branch_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE maintenance_block (
    block_id    INT           NOT NULL AUTO_INCREMENT,
    vehicle_id  INT           NOT NULL,
    from_date   DATE          NOT NULL,
    to_date     DATE          NOT NULL,
    reason      VARCHAR(100)  NOT NULL,
    PRIMARY KEY (block_id),
    CONSTRAINT chk_block_dates CHECK (to_date > from_date),
    CONSTRAINT fk_block_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (vehicle_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
