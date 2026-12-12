# AI Usage Log - Car Rental Project

Day 23: AI-generated stream pipelines and SQL reports, checked against known answers.

## Method

- Each requirement was written as a prompt and the AI draft was taken as the first version.
- Java: a fixed list of 10 bookings with hand-calculated answers. `Main` runs the AI draft and the corrected pipeline and compares each result with the expected text.
- SQL: a small test database `ai_check_db` with 14 bookings. `4_validate.sql` compares every draft and corrected view with an expected table, checking row count and row-by-row differences.
- A draft is accepted only when it matches the known answer. All six drafts failed, so all six were corrected and checked again.

## Summary

| ID | Area | Problem in the AI draft | Result before | Result after |
|----|------|-------------------------|---------------|--------------|
| S1 | Stream | Cancelled bookings counted, result not ordered | FAIL | PASS |
| S2 | Stream | Ascending sort returns the lowest spenders, side effect inside forEach | FAIL | PASS |
| S3 | Stream | Wrong collector, toMap throws on duplicate keys | FAIL | PASS |
| Q1 | SQL | Wrong join type, branch with no bookings lost, no status filter | FAIL | PASS |
| Q2 | SQL | Missing GROUP BY column merges two customers, cancelled bookings counted | FAIL | PASS |
| Q3 | SQL | Condition missing in WHERE, HAVING counts unfiltered rows | FAIL | PASS |

## Stream Pipelines

### S1 Revenue per branch

Prompt: Total rental revenue per branch from bookings that are not cancelled, highest first.

AI draft:
```java
bookings.stream()
        .collect(Collectors.groupingBy(Booking::branch,
                Collectors.reducing(BigDecimal.ZERO, Booking::amount, BigDecimal::add)));
```

Expected: Coimbatore=30200, Chennai=20200, Madurai=13600

Actual: Coimbatore=30200, Chennai=33200, Madurai=15400

Problem: no filter on cancelled bookings, so cancelled amounts of 13000 and 1800 were added. The result is a plain HashMap, so the highest-first order is not guaranteed.

Corrected:
```java
bookings.stream()
        .filter(b -> b.status() != BookingStatus.CANCELLED)
        .collect(Collectors.groupingBy(Booking::branch,
                Collectors.reducing(BigDecimal.ZERO, Booking::amount, BigDecimal::add)))
        .entrySet().stream()
        .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
```

Result after correction: PASS

### S2 Top customers

Prompt: Names of the top 3 customers by total spend, cancelled bookings excluded.

AI draft:
```java
List<String> names = new ArrayList<>();
bookings.stream()
        .filter(b -> b.status() != BookingStatus.CANCELLED)
        .collect(Collectors.groupingBy(Booking::customer,
                Collectors.reducing(BigDecimal.ZERO, Booking::amount, BigDecimal::add)))
        .entrySet().stream()
        .sorted(Map.Entry.comparingByValue())
        .limit(limit)
        .forEach(entry -> names.add(entry.getKey()));
return names;
```

Expected: Meena, Divya, Sneha

Actual: Arun, Sneha, Divya

Problem: comparingByValue sorts ascending, so the draft returned the lowest spenders. The pipeline also adds to an outside list inside forEach, which is a side effect and would break if the stream were made parallel.

Corrected:
```java
return spendBy(bookings, Booking::customer).entrySet().stream()
        .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
        .limit(limit)
        .map(Map.Entry::getKey)
        .toList();
```

Result after correction: PASS

### S3 Average rental days

Prompt: Average rental days per vehicle category for completed bookings, rounded to one decimal.

AI draft:
```java
bookings.stream()
        .filter(b -> b.status() == BookingStatus.COMPLETED)
        .collect(Collectors.toMap(Booking::category, b -> (double) b.days()));
```

Expected: Hatchback=3.3, SUV=3.5, Sedan=3.0

Actual: IllegalStateException: Duplicate key Sedan (attempted merging values 2.0 and 4.0)

Problem: toMap is not a grouping collector. It fails as soon as two bookings share a category, and it never calculates an average or rounds.

Corrected:
```java
bookings.stream()
        .filter(b -> b.status() == BookingStatus.COMPLETED)
        .collect(Collectors.groupingBy(Booking::category, TreeMap::new,
                Collectors.collectingAndThen(Collectors.averagingInt(Booking::days),
                        average -> Math.round(average * 10) / 10.0)));
```

Result after correction: PASS

## SQL Reports

### Q1 Revenue per branch

Prompt: Total rental revenue per branch for completed and active bookings. Branches with no bookings must still appear with 0.

AI draft:
```sql
SELECT br.branch_name, SUM(b.rental_amount) AS revenue
FROM branch br
JOIN vehicle v ON v.branch_id = br.branch_id
JOIN booking b ON b.vehicle_id = v.vehicle_id
GROUP BY br.branch_name;
```

Expected: 4 rows - Chennai 24800, Coimbatore 28800, Madurai 19300, Trichy 0

Actual: 3 rows - Chennai 24800, Coimbatore 30600, Madurai 30500

Problem: INNER JOIN drops Trichy, which has no bookings. There is no status filter, so cancelled and other bookings inflate Coimbatore and Madurai.

Corrected:
```sql
SELECT br.branch_name, COALESCE(SUM(b.rental_amount), 0) AS revenue
FROM branch br
LEFT JOIN vehicle v ON v.branch_id = br.branch_id
LEFT JOIN booking b ON b.vehicle_id = v.vehicle_id AND b.status IN ('COMPLETED', 'ACTIVE')
GROUP BY br.branch_id, br.branch_name;
```

The status condition sits in the ON clause. In WHERE it would remove the NULL rows and turn the LEFT JOIN back into an inner join.

Result after correction: PASS (4 rows, 0 mismatches)

### Q2 Frequent customers

Prompt: Customers with more than 2 bookings, not counting cancelled bookings.

AI draft:
```sql
SELECT c.customer_name, COUNT(*) AS bookings
FROM customer c
JOIN booking b ON b.customer_id = c.customer_id
GROUP BY c.customer_name
HAVING COUNT(*) > 2;
```

Expected: 2 rows - Divya Nair 3, Meena Lakshmi 3

Actual: 3 rows - Arun Kumar 4, Divya Nair 3, Meena Lakshmi 4

Problem: grouping by name alone merges two different customers called Arun Kumar, who have 2 bookings each. Cancelled bookings are also counted, which raises Meena from 3 to 4.

Corrected:
```sql
SELECT c.customer_id, c.customer_name, COUNT(*) AS bookings
FROM customer c
JOIN booking b ON b.customer_id = c.customer_id
WHERE b.status <> 'CANCELLED'
GROUP BY c.customer_id, c.customer_name
HAVING COUNT(*) > 2;
```

Result after correction: PASS (2 rows, 0 mismatches)

### Q3 Category averages

Prompt: Average booking amount per vehicle category using completed bookings only, for categories with at least 4 completed bookings.

AI draft:
```sql
SELECT v.category, ROUND(AVG(b.rental_amount), 2) AS avg_amount
FROM vehicle v
JOIN booking b ON b.vehicle_id = v.vehicle_id
GROUP BY v.category
HAVING COUNT(*) >= 4;
```

Expected: 1 row - Hatchback 5400.00

Actual: 3 rows - Hatchback 4500.00, Sedan 6350.00, SUV 8375.00

Problem: the completed-only condition was left out. HAVING can only test the groups after they are built, so it counted and averaged every booking. The row condition belongs in WHERE and the group condition in HAVING.

Corrected:
```sql
SELECT v.category, ROUND(AVG(b.rental_amount), 2) AS avg_amount
FROM vehicle v
JOIN booking b ON b.vehicle_id = v.vehicle_id
WHERE b.status = 'COMPLETED'
GROUP BY v.category
HAVING COUNT(*) >= 4;
```

Result after correction: PASS (1 row, 0 mismatches)

## Lessons

- Check filters first. Four of the six drafts ignored the cancelled or completed condition.
- A passing run on a tiny dataset means little unless the data contains the tricky cases: a branch with no bookings, two customers with the same name, a cancelled booking and duplicate categories.
- Prefer groupingBy over toMap for aggregation, and keep stream stages free of side effects.
- Decide WHERE or HAVING by asking whether the condition applies to rows or to groups.
