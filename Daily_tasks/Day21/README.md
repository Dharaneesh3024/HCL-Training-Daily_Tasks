# Day 21 - Views, Indexing and Constraints

Business-rule constraints, indexes, EXPLAIN comparison, cascading deletes and views, practised on the e-commerce database and applied to the car rental project.

## Contents

```
ecommerce-db/
  schema.sql        tables for shop_db
  seed.sql          sample data
  joins.sql         Day 20 reporting questions
  constraints.sql   constraints, foreign key rules, index and views
  tests.sql         bad-data and cascade proofs
  explain.sql       EXPLAIN before and after the index
rental-db/
  constraints.sql   constraints, foreign key rules, 2 indexes and a view
  tests.sql         bad-data and cascade proofs
  explain.sql       EXPLAIN with and without each index
```

## Constraints

| Type | Examples |
|------|----------|
| NOT NULL | customer name, order date |
| UNIQUE | customer email, product name, vehicle plate, one licence per customer |
| CHECK | positive price, valid order and booking status, 10-digit phone, fuel 0 to 100, end date after start date |
| DEFAULT | order status PLACED, booking status CONFIRMED, order date today |
| PRIMARY KEY | composite key on order_items |
| FOREIGN KEY | every child table references its parent |

## Foreign Key Rules

| Relationship | Rule |
|--------------|------|
| order_items to orders | ON DELETE CASCADE |
| products to suppliers | ON DELETE SET NULL |
| employees to manager | ON DELETE SET NULL |
| orders to customers | ON DELETE RESTRICT |
| products to categories | ON DELETE RESTRICT |
| pickup, return, extra charges to booking | ON DELETE CASCADE |
| maintenance blocks to vehicle | ON DELETE CASCADE |
| licence to customer | ON DELETE CASCADE |
| booking to customer and vehicle | ON DELETE RESTRICT |

## Indexes

| Index | Table | Purpose |
|-------|-------|---------|
| idx_orders_customer_date (customer_id, order_date) | orders | customer order history by date |
| idx_booking_vehicle_dates (vehicle_id, start_date, end_date) | booking | vehicle availability check |
| idx_booking_status_start (status, start_date) | booking | filtering bookings by status and date |

On a 100,000-row test table, EXPLAIN changes from a full scan of 100,000 rows to a range lookup of about 14 rows after adding the composite index.

## Views

| View | Purpose |
|------|---------|
| v_customer_sales | orders and revenue per customer |
| v_customer_public | customer data without the email column |
| v_booking_report | bookings with customer, vehicle, branch and extra charges |

## Key Notes

- A composite index is used from its leftmost column. A filter on order_date alone cannot seek into (customer_id, order_date).
- CHECK, UNIQUE and FOREIGN KEY errors stop the statement, so bad data never reaches the table.
- RESTRICT protects records that other tables depend on. CASCADE removes dependent rows. SET NULL keeps them and clears the link.
- A view hides columns and repeats complex joins without storing extra data.

## Commit

```
day-21: views-indexing-constraints
```
