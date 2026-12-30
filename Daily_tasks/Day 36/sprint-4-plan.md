# Sprint 4 Plan & Updated Backlog

## Sprint 4 Goal

Secure the car rental services with stateless JWT authentication, role-based access control, ownership checks, security review, and focused JUnit 5 unit tests.

## Updated Backlog

| ID | Story / Task | Target | Status |
|---|---|---|---|
| S3-01 | Vehicle CRUD, pagination, sorting, filtering | Sprint 3 | Done |
| S3-02 | Maintenance blocks & overlap validation | Sprint 3 | Done |
| S3-03 | Transactional booking flow with `@Version` locking | Sprint 3 | Done |
| S3-04 | Swagger / OpenAPI docs & Sprint 3 demo | Sprint 3 | Done |
| S4-01 | Spring Security basics, BCrypt users, RBAC matrix | Day 37 | Planned |
| S4-02 | JWT login/refresh/logout, 5-min expiry, revocation list, `OncePerRequestFilter`, IDOR checks | Day 38 | Planned |
| S4-03 | AI security review & Flaw Hunt report + `AI-USAGE.md` | Day 39 | Planned |
| S4-04 | JUnit 5 unit tests (`FeeCalculator`, `ChargePolicy` strategies, `Booking` rules) | Day 40 | Planned |

## Definition of Done (Sprint 4)

- Unauthenticated, tampered, expired, and revoked tokens return `401 Unauthorized` as `application/problem+json`.
- Customers can access and cancel only their own bookings (`403 Forbidden` on another customer's resource).
- Refresh token rotation works and old refresh tokens cannot be reused.
- Security flaw hunt findings are documented and fixed.
- All JUnit 5 unit and boundary tests pass.
