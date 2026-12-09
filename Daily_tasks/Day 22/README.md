# Day 22 - Transactions

COMMIT and ROLLBACK, ACID, savepoints, isolation levels and row locking, practised on a bank transfer lab and applied to the car rental booking operation. Tested on MySQL 8.0.

## Contents

```
bank-lab/
  schema.sql          account and transfer_log tables
  seed.sql            three sample accounts
  transactions.sql    commit, forced rollback, savepoint, autocommit
  two-session/        paired scripts for two connections
rental-db/
  transactions.sql    sp_create_booking and rollback demo
  two-session/        double booking and its fix
```

## Bank Transfer Lab

| Demo | What it shows |
|------|---------------|
| Committed transfer | Debit, credit and log entry become permanent together |
| Forced failure | Overdraft breaks the CHECK rule, the whole transfer is rolled back |
| SAVEPOINT | Only the work after the savepoint is undone |
| autocommit | With autocommit off a change can be discarded, with it on each statement commits itself |

## Two-Session Demos

| Pair | Result |
|------|--------|
| lost_update | Both sessions read 5000, the final balance is 4500 instead of 3500 |
| select_for_update | The second session waits for the first, the final balance is 3500 |
| dirty_read | READ UNCOMMITTED shows a change that is later rolled back |
| non_repeatable_read | READ COMMITTED returns a different value for the same query |
| phantom_read | READ COMMITTED shows a new row inside one transaction |

REPEATABLE READ, the MySQL default, keeps the first snapshot until the transaction ends.

## Project Operation

The most concurrency-sensitive operation is creating a booking, because two customers must never get the same vehicle for overlapping dates.

`sp_create_booking` runs these steps in one transaction:
1. Lock the vehicle row with SELECT FOR UPDATE.
2. Check for overlapping bookings and maintenance blocks.
3. Insert the booking and COMMIT, or ROLLBACK with a message.
4. Any SQL error is caught by an exit handler that rolls back.

| Call | Outcome |
|------|---------|
| Free dates | COMMITTED |
| Overlapping dates | REJECTED, vehicle not available |
| Maintenance dates | REJECTED, vehicle not available |
| End date before start date | FAILED, rolled back |

The two-session pair shows the problem and the fix. Without the lock both sessions see no clash and the vehicle is double booked. With the lock the second session waits, sees the clash and rolls back.

## Key Notes

- Atomicity means all steps of a transaction succeed or none do.
- A transaction is needed whenever several statements must stay consistent together.
- SELECT FOR UPDATE locks the rows it reads until COMMIT or ROLLBACK.
- A lost update happens when two sessions read the same value and both write back a result based on it.
- Higher isolation prevents more anomalies but allows less concurrency.

## Commit

```
day-22: transactions
```
