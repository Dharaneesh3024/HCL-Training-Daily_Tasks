USE bank_db;
START TRANSACTION;
UPDATE account SET balance = balance - 4000 WHERE account_id = 1;
ROLLBACK;
