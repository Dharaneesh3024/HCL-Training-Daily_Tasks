DROP DATABASE IF EXISTS company_db;
CREATE DATABASE company_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE company_db;

CREATE TABLE departments (
    dept_id    INT          NOT NULL AUTO_INCREMENT,
    dept_name  VARCHAR(50)  NOT NULL,
    location   VARCHAR(50)  NOT NULL,
    PRIMARY KEY (dept_id),
    UNIQUE KEY uq_departments_name (dept_name)
);

CREATE TABLE employees (
    emp_id      INT           NOT NULL AUTO_INCREMENT,
    first_name  VARCHAR(40)   NOT NULL,
    last_name   VARCHAR(40)   NOT NULL,
    email       VARCHAR(100)  NOT NULL,
    dept_id     INT           NULL,
    manager_id  INT           NULL,
    salary      DECIMAL(10,2) NOT NULL,
    hire_date   DATE          NOT NULL,
    is_active   BOOLEAN       NOT NULL DEFAULT TRUE,
    PRIMARY KEY (emp_id),
    UNIQUE KEY uq_employees_email (email),
    CONSTRAINT chk_employees_salary CHECK (salary > 0),
    CONSTRAINT fk_employees_dept FOREIGN KEY (dept_id) REFERENCES departments (dept_id),
    CONSTRAINT fk_employees_manager FOREIGN KEY (manager_id) REFERENCES employees (emp_id)
);
