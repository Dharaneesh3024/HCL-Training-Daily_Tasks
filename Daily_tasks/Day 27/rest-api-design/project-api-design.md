# Car Rental API Design

Base path: /api/v1
Format: JSON for requests and responses, dates as ISO 8601 (2026-12-20T10:00:00)
Auth: bearer token on every request, no server session
Roles: ADMIN, STAFF, CUSTOMER
Errors: problem details with status, title and detail

Existing sample endpoints (/api/vehicles, /api/vehicles/{id}, /api/vehicles/{id}/quote, /api/settings) move under /api/v1 and are extended below.

## Branches (FR1)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| GET | /branches | none | list of branches | 200, 401 | any |
| POST | /branches | name, city, address | created branch | 201, 400, 401, 403, 409 (duplicate name), 422 | ADMIN |
| GET | /branches/{id} | none | branch | 200, 401, 404 | any |
| PUT | /branches/{id} | name, city, address | updated branch | 200, 400, 401, 403, 404, 422 | ADMIN |
| DELETE | /branches/{id} | none | empty | 204, 401, 403, 404, 409 (has vehicles) | ADMIN |

## Vehicles (FR1, FR2)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| GET | /vehicles | query: branchId, category, availableFrom, availableTo, page, size | list of vehicles, only available ones when dates are given | 200, 400 (bad dates), 401 | any |
| POST | /vehicles | plate, model, category, branchId, dailyRate | created vehicle | 201, 400, 401, 403, 409 (duplicate plate), 422 | ADMIN |
| GET | /vehicles/{id} | none | vehicle | 200, 401, 404 | any |
| PUT | /vehicles/{id} | plate, model, category, branchId, dailyRate | updated vehicle | 200, 400, 401, 403, 404, 409, 422 | ADMIN |
| PATCH | /vehicles/{id} | any of dailyRate, branchId, active | updated vehicle | 200, 400, 401, 403, 404, 422 | ADMIN |
| DELETE | /vehicles/{id} | none | empty | 204, 401, 403, 404, 409 (has bookings) | ADMIN |
| GET | /vehicles/{id}/quote | query: days | vehicleId, days, rentalAmount, lateFeePerDay | 200, 400 (days outside limit), 401, 404 | any |

## Maintenance Blocks (FR7)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| GET | /vehicles/{id}/maintenance-blocks | none | list of blocks | 200, 401, 403, 404 | ADMIN |
| POST | /vehicles/{id}/maintenance-blocks | startDate, endDate, reason | created block | 201, 400, 401, 403, 404, 409 (overlaps a booking), 422 | ADMIN |
| DELETE | /vehicles/{id}/maintenance-blocks/{blockId} | none | empty | 204, 401, 403, 404 | ADMIN |

## Customers and Licence (FR3)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| POST | /customers | name, email, phone | created customer | 201, 400, 409 (email exists), 422 | public |
| GET | /customers/{id} | none | customer | 200, 401, 403, 404 | owner, STAFF, ADMIN |
| PUT | /customers/{id}/licence | licenceNumber, issuingState, expiryDate | licence | 200, 400, 401, 403, 404, 422 (expired) | owner |
| GET | /customers/{id}/licence | none | licence | 200, 401, 403, 404 | owner, STAFF |
| GET | /customers/{id}/bookings | query: status | list of bookings | 200, 401, 403, 404 | owner, STAFF |

## Bookings (FR3)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| POST | /bookings | customerId, vehicleId, startDate, endDate (header Idempotency-Key) | created booking with status CONFIRMED | 201, 400, 401, 403, 404, 409 (vehicle not free), 422 (no valid licence, length over limit) | CUSTOMER |
| GET | /bookings | query: customerId, vehicleId, status, page, size | list of bookings | 200, 400, 401, 403 | STAFF, ADMIN |
| GET | /bookings/{id} | none | booking | 200, 401, 403, 404 | owner, STAFF |
| PATCH | /bookings/{id} | startDate, endDate | updated booking | 200, 400, 401, 403, 404, 409, 422 | owner |
| POST | /bookings/{id}/cancellation | reason | cancellation record | 201, 401, 403, 404, 409 (already picked up or cancelled) | owner, STAFF |

## Pickup and Return (FR4, FR5)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| POST | /bookings/{id}/pickup | odometer, fuelLevel | pickup record, booking status PICKED_UP | 201, 400, 401, 403, 404, 409 (already picked up or not confirmed), 422 | STAFF |
| GET | /bookings/{id}/pickup | none | pickup record | 200, 401, 403, 404 | owner, STAFF |
| POST | /bookings/{id}/return | odometer, fuelLevel, inspectionNotes | return record, booking status RETURNED | 201, 400, 401, 403, 404, 409 (not picked up or already returned), 422 (odometer below pickup) | STAFF |
| GET | /bookings/{id}/return | none | return record | 200, 401, 403, 404 | owner, STAFF |

## Charges (FR6)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| GET | /bookings/{id}/charges | none | rentalAmount, extraKmCharge, fuelCharge, lateFee, total, state ESTIMATED or FINAL | 200, 401, 403, 404 | owner, STAFF |

## Reports and Settings (FR8)

| Method | URL | Request | Response | Status codes | Role |
|--------|-----|---------|----------|--------------|------|
| GET | /reports/utilisation | query: from, to, branchId | per vehicle and overall utilisation percent | 200, 400, 401, 403 | ADMIN |
| GET | /settings | none | active profiles and rental settings | 200, 401, 403 | ADMIN |

## Rules Followed

| Rule | How it is applied |
|------|-------------------|
| Plural nouns, lowercase, hyphens | /vehicles, /maintenance-blocks, no verbs in any URL |
| Nesting only one level when the child belongs to the parent | /vehicles/{id}/maintenance-blocks, /bookings/{id}/pickup |
| Versioning | every URL starts with /api/v1 |
| GET is safe | no GET changes data, charges are computed on read |
| PUT, PATCH, DELETE are idempotent | repeating gives the same state, a repeated DELETE returns 404 |
| POST creates | returns 201 with a Location header and the created body |
| Actions as nouns | cancellation, pickup and return are records created with POST |
| Stateless | token on each request, no session or server side cart |
| 400 vs 422 | 400 for malformed input or bad parameters, 422 for valid format that breaks a business rule |
| 401 vs 403 | 401 for missing or bad token, 403 for a role or ownership failure |
| 409 | state conflicts such as double booking, duplicates, already returned |
| 500 | only for unexpected failures, never for validation |
| Retry safety | POST /bookings accepts an Idempotency-Key so a retry does not double book |
