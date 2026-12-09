USE shop_db;

DROP TABLE IF EXISTS orders_big;
CREATE TABLE orders_big (
    order_id     INT         NOT NULL AUTO_INCREMENT,
    customer_id  INT         NOT NULL,
    order_date   DATE        NOT NULL,
    status       VARCHAR(12) NOT NULL,
    PRIMARY KEY (order_id)
);

INSERT INTO orders_big (customer_id, order_date, status)
SELECT 1 + MOD(n, 5000),
       DATE_ADD('2025-01-01', INTERVAL MOD(n, 700) DAY),
       'DELIVERED'
FROM (
    SELECT a.d + b.d * 10 + c.d * 100 + d.d * 1000 + e.d * 10000 AS n
    FROM (SELECT 0 d UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) a,
         (SELECT 0 d UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) b,
         (SELECT 0 d UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) c,
         (SELECT 0 d UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) d,
         (SELECT 0 d UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9) e
) nums;

SELECT COUNT(*) AS rows_loaded FROM orders_big;

SELECT 'BEFORE: no index on customer_id and order_date' AS step;
EXPLAIN SELECT order_id, order_date FROM orders_big
WHERE customer_id = 1234 AND order_date >= '2025-06-01';

CREATE INDEX idx_big_customer_date ON orders_big (customer_id, order_date);

SELECT 'AFTER: composite index (customer_id, order_date)' AS step;
EXPLAIN SELECT order_id, order_date FROM orders_big
WHERE customer_id = 1234 AND order_date >= '2025-06-01';

SELECT 'COLUMN ORDER: date alone scans the whole index, leftmost column is missing' AS step;
EXPLAIN SELECT order_id FROM orders_big
WHERE order_date >= '2026-11-01';

SELECT 'UNIQUE INDEX: lookup by a unique column on the real table' AS step;
EXPLAIN SELECT * FROM customers WHERE email = 'arun.kumar@mail.com';

DROP TABLE orders_big;
