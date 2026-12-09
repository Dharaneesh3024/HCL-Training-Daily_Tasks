USE shop_db;

ALTER TABLE customers
    ADD CONSTRAINT chk_customer_email CHECK (email LIKE '%_@_%._%');

ALTER TABLE products
    ADD CONSTRAINT uq_product_name UNIQUE (product_name),
    ADD CONSTRAINT chk_product_price CHECK (price > 0);

ALTER TABLE orders
    MODIFY order_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    MODIFY status VARCHAR(12) NOT NULL DEFAULT 'PLACED',
    ADD CONSTRAINT chk_order_status CHECK (status IN ('PLACED', 'SHIPPED', 'DELIVERED', 'CANCELLED'));

ALTER TABLE order_items
    ADD CONSTRAINT chk_item_price CHECK (unit_price >= 0);

ALTER TABLE products DROP FOREIGN KEY fk_products_category, DROP FOREIGN KEY fk_products_supplier;
ALTER TABLE products
    ADD CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (category_id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_products_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id) ON DELETE SET NULL;

ALTER TABLE orders DROP FOREIGN KEY fk_orders_customer;
ALTER TABLE orders
    ADD CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (customer_id) ON DELETE RESTRICT;

ALTER TABLE order_items DROP FOREIGN KEY fk_items_order, DROP FOREIGN KEY fk_items_product;
ALTER TABLE order_items
    ADD CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE RESTRICT;

ALTER TABLE employees DROP FOREIGN KEY fk_employees_manager;
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_manager FOREIGN KEY (manager_id) REFERENCES employees (employee_id) ON DELETE SET NULL;

CREATE INDEX idx_orders_customer_date ON orders (customer_id, order_date);

CREATE OR REPLACE VIEW v_customer_sales AS
SELECT c.customer_id, c.name, c.city,
       COUNT(DISTINCT o.order_id) AS orders_placed,
       COALESCE(SUM(i.quantity * i.unit_price), 0) AS revenue
FROM customers c
LEFT JOIN orders o ON o.customer_id = c.customer_id AND o.status <> 'CANCELLED'
LEFT JOIN order_items i ON i.order_id = o.order_id
GROUP BY c.customer_id, c.name, c.city;

CREATE OR REPLACE VIEW v_customer_public AS
SELECT customer_id, name, city
FROM customers;
