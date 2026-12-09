USE shop_db;

-- 1. Every order with the customer name and the order total
SELECT o.order_id, c.name AS customer, o.order_date, o.status,
       SUM(i.quantity * i.unit_price) AS order_total
FROM orders o
INNER JOIN customers c ON c.customer_id = o.customer_id
INNER JOIN order_items i ON i.order_id = o.order_id
GROUP BY o.order_id, c.name, o.order_date, o.status
ORDER BY o.order_id;

-- 2. Customers who have never placed an order
SELECT c.customer_id, c.name, c.city
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;

-- 3. Revenue per category from non-cancelled orders
SELECT cat.category_name,
       SUM(i.quantity * i.unit_price) AS revenue
FROM categories cat
INNER JOIN products p ON p.category_id = cat.category_id
INNER JOIN order_items i ON i.product_id = p.product_id
INNER JOIN orders o ON o.order_id = i.order_id
WHERE o.status <> 'CANCELLED'
GROUP BY cat.category_name
ORDER BY revenue DESC;

-- 4. Categories whose average order line value is above 1500
SELECT cat.category_name,
       ROUND(AVG(i.quantity * i.unit_price), 2) AS avg_line_value
FROM categories cat
INNER JOIN products p ON p.category_id = cat.category_id
INNER JOIN order_items i ON i.product_id = p.product_id
GROUP BY cat.category_name
HAVING AVG(i.quantity * i.unit_price) > 1500
ORDER BY avg_line_value DESC;

-- 5. Employee and manager pairs (self join)
SELECT e.name AS employee, e.title, COALESCE(m.name, 'None') AS manager
FROM employees e
LEFT JOIN employees m ON m.employee_id = e.manager_id
ORDER BY e.employee_id;

-- 6. Full list of products and suppliers (FULL OUTER JOIN using UNION)
SELECT p.product_name, s.supplier_name
FROM products p
LEFT JOIN suppliers s ON s.supplier_id = p.supplier_id
UNION
SELECT p.product_name, s.supplier_name
FROM products p
RIGHT JOIN suppliers s ON s.supplier_id = p.supplier_id
ORDER BY supplier_name, product_name;

-- 7. Products that were never ordered (RIGHT JOIN written from the product side)
SELECT p.product_id, p.product_name, p.price
FROM order_items i
RIGHT JOIN products p ON p.product_id = i.product_id
WHERE i.order_id IS NULL;

-- 8. Orders per customer: COUNT(*) against COUNT(column)
SELECT c.name,
       COUNT(*) AS count_star,
       COUNT(o.order_id) AS count_orders
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.name
ORDER BY count_orders DESC, c.name;

-- 9. Customers with more than two orders
SELECT c.name, COUNT(*) AS orders_placed
FROM customers c
INNER JOIN orders o ON o.customer_id = c.customer_id
GROUP BY c.customer_id, c.name
HAVING COUNT(*) > 2
ORDER BY orders_placed DESC;

-- 10. Cities with delivered revenue above 3000 (WHERE filters rows, HAVING filters groups)
SELECT c.city,
       COUNT(DISTINCT o.order_id) AS delivered_orders,
       SUM(i.quantity * i.unit_price) AS revenue,
       ROUND(AVG(i.quantity * i.unit_price), 2) AS avg_line_value
FROM customers c
INNER JOIN orders o ON o.customer_id = c.customer_id
INNER JOIN order_items i ON i.order_id = o.order_id
WHERE o.status = 'DELIVERED'
GROUP BY c.city
HAVING SUM(i.quantity * i.unit_price) > 3000
ORDER BY revenue DESC;
