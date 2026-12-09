USE bank_db;

DROP PROCEDURE IF EXISTS sp_transfer;
DELIMITER //
CREATE PROCEDURE sp_transfer(IN p_from INT, IN p_to INT, IN p_amount DECIMAL(12,2))
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'FAILED, rolled back' AS result;
    END;

    START TRANSACTION;
    UPDATE account SET balance = balance + p_amount WHERE account_id = p_to;
    UPDATE account SET balance = balance - p_amount WHERE account_id = p_from;
    INSERT INTO transfer_log (from_account, to_account, amount) VALUES (p_from, p_to, p_amount);
    COMMIT;
    SELECT 'COMMITTED' AS result;
END //
DELIMITER ;

SELECT @@autocommit AS autocommit_default;

SELECT 'Transfer 1000 from account 1 to account 2, COMMIT' AS step;
START TRANSACTION;
UPDATE account SET balance = balance - 1000 WHERE account_id = 1;
UPDATE account SET balance = balance + 1000 WHERE account_id = 2;
INSERT INTO transfer_log (from_account, to_account, amount) VALUES (1, 2, 1000);
COMMIT;
SELECT account_id, holder, balance FROM account ORDER BY account_id;
SELECT COUNT(*) AS log_rows FROM transfer_log;

SELECT 'Transfer 2000 from account 3 (balance 1000), forced failure, ROLLBACK' AS step;
CALL sp_transfer(3, 2, 2000);
SELECT account_id, holder, balance FROM account ORDER BY account_id;
SELECT COUNT(*) AS log_rows FROM transfer_log;

SELECT 'Successful transfer through the procedure' AS step;
CALL sp_transfer(2, 3, 500);
SELECT account_id, holder, balance FROM account ORDER BY account_id;

SELECT 'SAVEPOINT: undo only the second half' AS step;
START TRANSACTION;
UPDATE account SET balance = balance - 100 WHERE account_id = 1;
SAVEPOINT after_debit;
UPDATE account SET balance = balance + 100 WHERE account_id = 3;
SELECT account_id, balance FROM account ORDER BY account_id;
ROLLBACK TO SAVEPOINT after_debit;
SELECT account_id, balance FROM account ORDER BY account_id;
ROLLBACK;
SELECT account_id, balance FROM account ORDER BY account_id;

SELECT 'autocommit off: change is discarded by ROLLBACK' AS step;
SET autocommit = 0;
UPDATE account SET balance = 0 WHERE account_id = 1;
SELECT account_id, balance FROM account WHERE account_id = 1;
ROLLBACK;
SELECT account_id, balance FROM account WHERE account_id = 1;
SET autocommit = 1;

SELECT 'autocommit on: a single statement commits by itself' AS step;
UPDATE account SET balance = balance + 1 WHERE account_id = 3;
ROLLBACK;
SELECT account_id, balance FROM account WHERE account_id = 3;
