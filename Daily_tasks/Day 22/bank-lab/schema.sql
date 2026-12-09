DROP DATABASE IF EXISTS bank_db;
CREATE DATABASE bank_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bank_db;

CREATE TABLE account (
    account_id  INT           NOT NULL AUTO_INCREMENT,
    holder      VARCHAR(60)   NOT NULL,
    balance     DECIMAL(12,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (account_id),
    CONSTRAINT chk_account_balance CHECK (balance >= 0)
) ENGINE = InnoDB;

CREATE TABLE transfer_log (
    transfer_id   INT           NOT NULL AUTO_INCREMENT,
    from_account  INT           NOT NULL,
    to_account    INT           NOT NULL,
    amount        DECIMAL(12,2) NOT NULL,
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (transfer_id),
    CONSTRAINT chk_transfer_amount CHECK (amount > 0),
    CONSTRAINT fk_transfer_from FOREIGN KEY (from_account) REFERENCES account (account_id),
    CONSTRAINT fk_transfer_to FOREIGN KEY (to_account) REFERENCES account (account_id)
) ENGINE = InnoDB;
