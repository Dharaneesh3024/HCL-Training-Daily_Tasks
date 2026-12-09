USE shop_db;

SELECT 'NOT NULL: customer without a name' AS test;
INSERT INTO customers (name, email, city) VALUES (NULL, 'a@b.com', 'Chennai');

SELECT 'UNIQUE: duplicate customer email' AS test;
INSERT INTO customers (name, email, city) VALUES ('Test User', 'arun.kumar@mail.com', 'Chennai');

SELECT 'CHECK: malformed email' AS test;
INSERT INTO customers (name, email, city) VALUES ('Test User', 'not-an-email', 'Chennai');

SELECT 'CHECK: product price of zero' AS test;
INSERT INTO products (product_name, category_id, supplier_id, price) VALUES ('Free Item', 1, 1, 0);

SELECT 'UNIQUE: duplicate product name' AS test;
INSERT INTO products (product_name, category_id, supplier_id, price) VALUES ('Wireless Mouse', 1, 1, 500);

SELECT 'CHECK: invalid order status' AS test;
INSERT INTO orders (customer_id, order_date, status) VALUES (1, '2026-12-01', 'LOST');

SELECT 'CHECK: zero quantity' AS test;
INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (1, 15, 0, 220);

SELECT 'PRIMARY KEY: same product twice in one order' AS test;
INSERT INTO order_items (order_id, product_id, quantity, unit_price)
SELECT order_id, product_id, 1, unit_price FROM order_items LIMIT 1;

SELECT 'FOREIGN KEY: order for a customer that does not exist' AS test;
INSERT INTO orders (customer_id, order_date, status) VALUES (999, '2026-12-01', 'PLACED');

SELECT 'DEFAULT: order inserted without date or status' AS test;
START TRANSACTION;
INSERT INTO orders (customer_id) VALUES (4);
SELECT order_id, customer_id, order_date = CURRENT_DATE AS date_is_today, status FROM orders ORDER BY order_id DESC LIMIT 1;
ROLLBACK;

SELECT 'RESTRICT: delete a customer who has orders' AS test;
DELETE FROM customers WHERE customer_id = 1;

SELECT 'RESTRICT: delete a category that has products' AS test;
DELETE FROM categories WHERE category_id = 1;

SELECT 'CASCADE: delete order 1, its items go with it' AS test;
START TRANSACTION;
SELECT COUNT(*) AS items_before FROM order_items WHERE order_id = 1;
DELETE FROM orders WHERE order_id = 1;
SELECT COUNT(*) AS items_after FROM order_items WHERE order_id = 1;
ROLLBACK;

SELECT 'SET NULL: delete supplier 1, its products keep existing without a supplier' AS test;
START TRANSACTION;
SELECT COUNT(*) AS linked_before FROM products WHERE supplier_id = 1;
DELETE FROM suppliers WHERE supplier_id = 1;
SELECT COUNT(*) AS linked_after FROM products WHERE supplier_id = 1;
SELECT product_name, supplier_id FROM products WHERE product_id IN (1, 2);
ROLLBACK;

SELECT 'SET NULL: delete a manager, the team is left without one' AS test;
START TRANSACTION;
DELETE FROM employees WHERE employee_id = 2;
SELECT name, manager_id FROM employees WHERE employee_id IN (4, 5);
ROLLBACK;

SELECT 'VIEW: reporting' AS test;
SELECT * FROM v_customer_sales ORDER BY revenue DESC LIMIT 5;

SELECT 'VIEW: security, email column is not exposed' AS test;
SELECT * FROM v_customer_public LIMIT 3;
SELECT email FROM v_customer_public LIMIT 1;
