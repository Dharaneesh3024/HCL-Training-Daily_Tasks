USE company_db;

-- 1. Employees earning between 50000 and 80000, highest first
SELECT emp_id, first_name, last_name, salary
FROM employees
WHERE salary BETWEEN 50000 AND 80000
ORDER BY salary DESC;

-- 2. Employees whose first name starts with A
SELECT emp_id, first_name, last_name
FROM employees
WHERE first_name LIKE 'A%'
ORDER BY first_name;

-- 3. Employees in Engineering (1) or Finance (3), by department then salary
SELECT emp_id, first_name, dept_id, salary
FROM employees
WHERE dept_id IN (1, 3)
ORDER BY dept_id, salary DESC;

-- 4. Employees whose last name ends with Kumar
SELECT emp_id, first_name, last_name
FROM employees
WHERE last_name LIKE '%Kumar';

-- 5. Employees not assigned to any department
SELECT emp_id, first_name, last_name, salary
FROM employees
WHERE dept_id IS NULL;

-- 6. Employees who joined on or after 1 January 2022, newest first
SELECT emp_id, first_name, hire_date
FROM employees
WHERE hire_date >= '2022-01-01'
ORDER BY hire_date DESC;

-- 7. Employees hired during 2018 and 2019
SELECT emp_id, first_name, hire_date
FROM employees
WHERE hire_date BETWEEN '2018-01-01' AND '2019-12-31'
ORDER BY hire_date;

-- 8. The five highest paid employees
SELECT emp_id, first_name, last_name, salary
FROM employees
ORDER BY salary DESC
LIMIT 5;

-- 9. The three lowest paid active employees
SELECT emp_id, first_name, salary
FROM employees
WHERE is_active = TRUE
ORDER BY salary ASC
LIMIT 3;

-- 10. Employees outside Engineering who have a manager and earn above 50000
SELECT emp_id, first_name, dept_id, manager_id, salary
FROM employees
WHERE dept_id <> 1
  AND manager_id IS NOT NULL
  AND salary > 50000
ORDER BY salary DESC;

-- 11. Employees paid outside the 40000 to 100000 range
SELECT emp_id, first_name, salary
FROM employees
WHERE salary NOT BETWEEN 40000 AND 100000
ORDER BY salary;

-- 12. Employees whose second letter is a, second page of five rows
SELECT emp_id, first_name, last_name
FROM employees
WHERE first_name LIKE '_a%'
ORDER BY emp_id
LIMIT 5 OFFSET 5;

-- Insert, update and delete practice
INSERT INTO employees (first_name, last_name, email, dept_id, manager_id, salary, hire_date)
VALUES ('Tarun', 'Kumar', 'tarun.kumar@company.com', 6, NULL, 52000.00, '2026-12-01');

SELECT emp_id, first_name, dept_id, salary FROM employees WHERE email = 'tarun.kumar@company.com';

UPDATE employees SET salary = 55000.00 WHERE email = 'tarun.kumar@company.com';

DELETE FROM employees WHERE email = 'tarun.kumar@company.com';

SELECT COUNT(*) AS employees_after_cleanup FROM employees;

-- Safe update inside a transaction, rolled back after checking the result
START TRANSACTION;

UPDATE employees
SET salary = salary * 1.10
WHERE dept_id = 1 AND is_active = TRUE;

SELECT ROW_COUNT() AS rows_changed;
SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 1 ORDER BY emp_id;

ROLLBACK;

SELECT emp_id, first_name, salary FROM employees WHERE dept_id = 1 ORDER BY emp_id;

-- Update that is kept: raise for one employee
START TRANSACTION;
UPDATE employees SET salary = 36000.00 WHERE emp_id = 24;
SELECT emp_id, first_name, salary FROM employees WHERE emp_id = 24;
COMMIT;

-- What happens without WHERE, tried on a copy and rolled back
CREATE TABLE employees_backup AS SELECT * FROM employees;

START TRANSACTION;
DELETE FROM employees_backup;
SELECT COUNT(*) AS rows_left_after_delete_without_where FROM employees_backup;
ROLLBACK;

SELECT COUNT(*) AS rows_after_rollback FROM employees_backup;

START TRANSACTION;
UPDATE employees_backup SET is_active = FALSE;
SELECT COUNT(*) AS inactive_after_update_without_where FROM employees_backup WHERE is_active = FALSE;
ROLLBACK;

SELECT COUNT(*) AS inactive_after_rollback FROM employees_backup WHERE is_active = FALSE;

DROP TABLE employees_backup;
