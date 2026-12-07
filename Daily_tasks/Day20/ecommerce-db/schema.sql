DROP DATABASE IF EXISTS shop_db;
CREATE DATABASE shop_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE shop_db;

CREATE TABLE categories (
    category_id    INT          NOT NULL AUTO_INCREMENT,
    category_name  VARCHAR(40)  NOT NULL,
    PRIMARY KEY (category_id),
    UNIQUE KEY uq_category_name (category_name)
);

CREATE TABLE suppliers (
    supplier_id    INT          NOT NULL AUTO_INCREMENT,
    supplier_name  VARCHAR(60)  NOT NULL,
    city           VARCHAR(40)  NOT NULL,
    PRIMARY KEY (supplier_id)
);

CREATE TABLE products (
    product_id    INT           NOT NULL AUTO_INCREMENT,
    product_name  VARCHAR(60)   NOT NULL,
    category_id   INT           NOT NULL,
    supplier_id   INT           NULL,
    price         DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (product_id),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (category_id),
    CONSTRAINT fk_products_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id)
);

CREATE TABLE customers (
    customer_id  INT           NOT NULL AUTO_INCREMENT,
    name         VARCHAR(60)   NOT NULL,
    email        VARCHAR(100)  NOT NULL,
    city         VARCHAR(40)   NOT NULL,
    PRIMARY KEY (customer_id),
    UNIQUE KEY uq_customer_email (email)
);

CREATE TABLE orders (
    order_id     INT          NOT NULL AUTO_INCREMENT,
    customer_id  INT          NOT NULL,
    order_date   DATE         NOT NULL,
    status       VARCHAR(12)  NOT NULL,
    PRIMARY KEY (order_id),
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
);

CREATE TABLE order_items (
    order_id    INT           NOT NULL,
    product_id  INT           NOT NULL,
    quantity    INT           NOT NULL,
    unit_price  DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_id, product_id),
    CONSTRAINT chk_items_quantity CHECK (quantity > 0),
    CONSTRAINT fk_items_order FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products (product_id)
);

CREATE TABLE employees (
    employee_id  INT          NOT NULL AUTO_INCREMENT,
    name         VARCHAR(60)  NOT NULL,
    title        VARCHAR(40)  NOT NULL,
    manager_id   INT          NULL,
    PRIMARY KEY (employee_id),
    CONSTRAINT fk_employees_manager FOREIGN KEY (manager_id) REFERENCES employees (employee_id)
);
