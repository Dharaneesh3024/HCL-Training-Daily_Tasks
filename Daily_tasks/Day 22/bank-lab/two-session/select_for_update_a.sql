USE bank_db;
START TRANSACTION;
SELECT balance INTO @bal FROM account WHERE account_id = 1 FOR UPDATE;
SELECT @bal AS read_by_a;
UPDATE account SET balance = @bal - 500 WHERE account_id = 1;
COMMIT;
SELECT balance FROM account WHERE account_id = 1;
