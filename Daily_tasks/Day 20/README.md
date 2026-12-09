# Day 20 - Joins and Aggregations

SQL joins, GROUP BY and HAVING, and aggregate functions, practised on an e-commerce sample database and applied to the car rental project.

## Contents

```
ecommerce-db/
  schema.sql    tables and constraints for shop_db
  seed.sql      sample data
  joins.sql     10 reporting questions
project/
  reports.sql   5 business reports for car_rental_db
```

## Setup

Tested on MariaDB 10.11 (MySQL-compatible syntax).

```
mysql -u root -p < ecommerce-db/schema.sql
mysql -u root -p < ecommerce-db/seed.sql
mysql -u root -p < ecommerce-db/joins.sql
```

The project reports need `car_rental_db` from Day 19 to be loaded first:

```
mysql -u root -p < project/reports.sql
```

## E-commerce Questions (joins.sql)

| No | Question | Concept |
|----|----------|---------|
| 1 | Orders with customer name and order total | INNER JOIN, SUM |
| 2 | Customers who never ordered | LEFT JOIN, IS NULL |
| 3 | Revenue per category | multi-table JOIN, GROUP BY |
| 4 | Categories with average line value above 1500 | HAVING, AVG |
| 5 | Employee and manager pairs | self join |
| 6 | Full list of products and suppliers | FULL OUTER JOIN via UNION |
| 7 | Products never ordered | RIGHT JOIN |
| 8 | Orders per customer | COUNT(*) vs COUNT(column) |
| 9 | Customers with more than 2 orders | GROUP BY, HAVING COUNT |
| 10 | Cities with delivered revenue above 3000 | WHERE vs HAVING |

## Project Reports (reports.sql)

| No | Report | Concept |
|----|--------|---------|
| 1 | Revenue and bookings per branch | JOIN, SUM, AVG |
| 2 | Extra charges by type above 500 | HAVING |
| 3 | Bookings and revenue per vehicle, including unbooked | LEFT JOIN, COALESCE |
| 4 | Repeat customers and total spend | HAVING COUNT |
| 5 | Vehicles off the road for 5 or more days | HAVING SUM |

## Key Notes

- INNER JOIN keeps only matching rows. LEFT and RIGHT JOIN keep every row from one side and fill gaps with NULL.
- MySQL has no FULL OUTER JOIN, so it is emulated with LEFT JOIN UNION RIGHT JOIN.
- A self join links a table to itself using aliases, for example employee to manager.
- WHERE filters rows before grouping. HAVING filters groups after aggregation.
- COUNT(*) counts every row. COUNT(column) skips NULLs, which is why customers with no orders show 1 and 0 in question 8.
- Every non-aggregated column in SELECT must appear in GROUP BY.

## Commit

```
day-20: joins-aggregations
```
