# Day 19 - CRUD Operations

SQL scripts for creating tables, inserting, updating and deleting rows, and filtering data with SELECT. The work is split into two databases: an employees and departments practice database, and the car rental project database.

## Project Structure

```
day-19/
|-- employee-db/
|   |-- schema.sql
|   |-- seed.sql
|   `-- queries.sql
`-- rental-db/
    |-- schema.sql
    |-- seed.sql
    `-- queries.sql
```

## Requirements

- MySQL 8 or MariaDB 10.5 or newer

## Run

Run the scripts in this order from each folder. Each `schema.sql` drops and recreates its database, so the scripts can be run again at any time.

```
mysql -u root -p < schema.sql
mysql -u root -p < seed.sql
mysql -u root -p < queries.sql
```

## employee-db

Database: `company_db`

| Table | Rows | Description |
|---|---|---|
| departments | 6 | Department name and location |
| employees | 30 | Name, email, department, manager, salary, hire date, active flag |

Concepts covered:

- DDL: CREATE DATABASE, CREATE TABLE, primary, foreign and unique keys, CHECK constraint
- Data types: INT, VARCHAR, DECIMAL, DATE, BOOLEAN
- Multi-row INSERT
- Filtering: WHERE, IN, BETWEEN, NOT BETWEEN, LIKE, IS NULL, IS NOT NULL
- Sorting and paging: ORDER BY, LIMIT, OFFSET
- INSERT, UPDATE and DELETE with WHERE
- Transactions: START TRANSACTION, COMMIT, ROLLBACK
- Effect of UPDATE and DELETE without WHERE, tried on a backup table and rolled back

`queries.sql` contains 12 filtering and sorting questions, followed by the DML and transaction practice.

## rental-db

Database: `car_rental_db`

| Table | Rows | Description |
|---|---|---|
| branch | 5 | Rental locations |
| staff | 10 | Employees of each branch |
| vehicle | 24 | Fleet with daily rate |
| customer | 22 | Customer details |
| driving_licence | 22 | One licence per customer |
| booking | 25 | Rentals with status and amount |
| pickup | 16 | Odometer and fuel at pickup |
| vehicle_return | 13 | Odometer, fuel and inspection notes at return |
| extra_charge | 14 | Late, fuel, damage and cleaning charges |
| maintenance_block | 6 | Dates when a vehicle is unavailable |

Design points:

- Relationships follow the project ER diagram (one branch has many vehicles, one booking has at most one pickup and one return, one customer has one licence)
- Foreign keys connect all related tables
- CHECK constraints protect dates, status values, fuel percentage and amounts
- Seed data has no overlapping bookings or maintenance blocks for the same vehicle

`queries.sql` contains 15 queries, including a search for vehicles free for a given period, followed by insert, update, delete and transaction practice. The data is left as seeded after the script finishes, except for one booking that is cancelled and committed.
