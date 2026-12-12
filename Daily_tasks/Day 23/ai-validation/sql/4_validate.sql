USE ai_check_db;

DROP TABLE IF EXISTS exp_q1;
DROP TABLE IF EXISTS exp_q2;
DROP TABLE IF EXISTS exp_q3;

CREATE TABLE exp_q1 (branch_name VARCHAR(60), revenue DECIMAL(12,2));
CREATE TABLE exp_q2 (customer_name VARCHAR(60), bookings BIGINT);
CREATE TABLE exp_q3 (category VARCHAR(20), avg_amount DECIMAL(12,2));

INSERT INTO exp_q1 VALUES ('Chennai', 24800.00), ('Coimbatore', 28800.00), ('Madurai', 19300.00), ('Trichy', 0.00);
INSERT INTO exp_q2 VALUES ('Divya Nair', 3), ('Meena Lakshmi', 3);
INSERT INTO exp_q3 VALUES ('Hatchback', 5400.00);

SELECT report, version, expected_rows, actual_rows, mismatching_rows,
       IF(mismatching_rows = 0 AND expected_rows = actual_rows, 'PASS', 'FAIL') AS verdict
FROM (
SELECT 'Q1 revenue per branch' AS report, 'draft' AS version,
       (SELECT COUNT(*) FROM exp_q1) AS expected_rows,
       (SELECT COUNT(*) FROM draft_q1) AS actual_rows,
       (SELECT COUNT(*) FROM (
            SELECT branch_name, revenue FROM (
                SELECT branch_name, revenue, 1 AS side FROM exp_q1
                UNION ALL
                SELECT branch_name, revenue, -1 AS side FROM (SELECT branch_name, CAST(revenue AS DECIMAL(12,2)) AS revenue FROM draft_q1) a
            ) d
            GROUP BY branch_name, revenue
            HAVING SUM(side) <> 0
        ) m) AS mismatching_rows
UNION ALL
SELECT 'Q1 revenue per branch' AS report, 'corrected' AS version,
       (SELECT COUNT(*) FROM exp_q1) AS expected_rows,
       (SELECT COUNT(*) FROM corrected_q1) AS actual_rows,
       (SELECT COUNT(*) FROM (
            SELECT branch_name, revenue FROM (
                SELECT branch_name, revenue, 1 AS side FROM exp_q1
                UNION ALL
                SELECT branch_name, revenue, -1 AS side FROM (SELECT branch_name, CAST(revenue AS DECIMAL(12,2)) AS revenue FROM corrected_q1) a
            ) d
            GROUP BY branch_name, revenue
            HAVING SUM(side) <> 0
        ) m) AS mismatching_rows
UNION ALL
SELECT 'Q2 customers with more than 2 bookings' AS report, 'draft' AS version,
       (SELECT COUNT(*) FROM exp_q2) AS expected_rows,
       (SELECT COUNT(*) FROM draft_q2) AS actual_rows,
       (SELECT COUNT(*) FROM (
            SELECT customer_name, bookings FROM (
                SELECT customer_name, bookings, 1 AS side FROM exp_q2
                UNION ALL
                SELECT customer_name, bookings, -1 AS side FROM (SELECT customer_name, bookings FROM draft_q2) a
            ) d
            GROUP BY customer_name, bookings
            HAVING SUM(side) <> 0
        ) m) AS mismatching_rows
UNION ALL
SELECT 'Q2 customers with more than 2 bookings' AS report, 'corrected' AS version,
       (SELECT COUNT(*) FROM exp_q2) AS expected_rows,
       (SELECT COUNT(*) FROM corrected_q2) AS actual_rows,
       (SELECT COUNT(*) FROM (
            SELECT customer_name, bookings FROM (
                SELECT customer_name, bookings, 1 AS side FROM exp_q2
                UNION ALL
                SELECT customer_name, bookings, -1 AS side FROM (SELECT customer_name, bookings FROM corrected_q2) a
            ) d
            GROUP BY customer_name, bookings
            HAVING SUM(side) <> 0
        ) m) AS mismatching_rows
UNION ALL
SELECT 'Q3 average amount per category' AS report, 'draft' AS version,
       (SELECT COUNT(*) FROM exp_q3) AS expected_rows,
       (SELECT COUNT(*) FROM draft_q3) AS actual_rows,
       (SELECT COUNT(*) FROM (
            SELECT category, avg_amount FROM (
                SELECT category, avg_amount, 1 AS side FROM exp_q3
                UNION ALL
                SELECT category, avg_amount, -1 AS side FROM (SELECT category, CAST(avg_amount AS DECIMAL(12,2)) AS avg_amount FROM draft_q3) a
            ) d
            GROUP BY category, avg_amount
            HAVING SUM(side) <> 0
        ) m) AS mismatching_rows
UNION ALL
SELECT 'Q3 average amount per category' AS report, 'corrected' AS version,
       (SELECT COUNT(*) FROM exp_q3) AS expected_rows,
       (SELECT COUNT(*) FROM corrected_q3) AS actual_rows,
       (SELECT COUNT(*) FROM (
            SELECT category, avg_amount FROM (
                SELECT category, avg_amount, 1 AS side FROM exp_q3
                UNION ALL
                SELECT category, avg_amount, -1 AS side FROM (SELECT category, CAST(avg_amount AS DECIMAL(12,2)) AS avg_amount FROM corrected_q3) a
            ) d
            GROUP BY category, avg_amount
            HAVING SUM(side) <> 0
        ) m) AS mismatching_rows
) results;
