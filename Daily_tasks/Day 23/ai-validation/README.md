# AI Output Validation - Streams and SQL

Day 23 work on checking AI-generated Java stream pipelines and SQL reports against test data with known answers. The full log is in AI-USAGE.md.

## Project Structure

```
AI-USAGE.md
java/src/com/dharan/aivalidation/
  Main.java            runs every draft and corrected pipeline against expected output
  model/               Booking and BookingStatus
  data/                TestBookings with 10 bookings
  drafts/              DraftReports, the AI versions
  reports/             BookingReports, the corrected versions
  check/               Check and Describe helpers
sql/
  1_test_schema_and_data.sql   test database ai_check_db
  2_ai_drafts.sql              AI report queries as views
  3_corrected_reports.sql      corrected queries as views
  4_validate.sql               expected tables and PASS or FAIL comparison
```

## Reports Checked

| ID | Report | Draft problem |
|----|--------|---------------|
| S1 | Revenue per branch | Cancelled bookings counted, unordered result |
| S2 | Top 3 customers | Ascending sort, side effect in forEach |
| S3 | Average rental days per category | toMap fails on duplicate keys |
| Q1 | Revenue per branch | Inner join loses a branch, no status filter |
| Q2 | Customers with more than 2 bookings | Grouped by name only, cancelled counted |
| Q3 | Average amount per category | Condition in HAVING instead of WHERE |

## Results

All six AI drafts failed their known-answer check and all six corrected versions pass.

| Check | Draft | Corrected |
|-------|-------|-----------|
| S1 | FAIL | PASS |
| S2 | FAIL | PASS |
| S3 | FAIL | PASS |
| Q1 | FAIL, 3 of 4 rows | PASS |
| Q2 | FAIL, 3 of 2 rows | PASS |
| Q3 | FAIL, 3 of 1 rows | PASS |

## Commit

```
day-23: ai-integration-modern-java
```
