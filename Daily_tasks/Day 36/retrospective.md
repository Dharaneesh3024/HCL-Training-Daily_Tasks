# Sprint 3 Retrospective

## What Went Well

- Clean layered architecture in `rental-service` (controllers, DTO records, mappers, services, repositories, Flyway migrations `V1`–`V5`).
- Optimistic locking (`@Version` + `OPTIMISTIC_FORCE_INCREMENT`) and Hibernate query-count tests (`NPlusOneTest`) verified real persistence bugs early.
- Consistent `ProblemDetail` (`application/problem+json`) error responses and OpenAPI documentation made Swagger demos straightforward.
- Day 35 code review caught minor currency scaling inconsistency in `VehicleService.quote(...)` and unnecessary service coupling in `MaintenanceService`.

## What to Improve

- All endpoints in `rental-service` are currently open—no authentication, RBAC, or customer ownership enforcement yet.
- Hard-coded dev database fallback credentials should never carry over unchanged into production configs.
- `FeeCalculator` and Charge Strategy rules need dedicated JUnit 5 parameterized and boundary tests beyond integration tests.
- Swagger docs and operational Actuator endpoints (`/actuator/env`, `/actuator/beans`) should be locked down outside `dev`.

## Action Items for Sprint 4

1. Build `auth-service` with BCrypt passwords, roles (`ADMIN`, `STAFF`, `CUSTOMER`), and signed JWTs.
2. Add short-lived access tokens (5 min), refresh token rotation, logout revocation, and `OncePerRequestFilter` validation.
3. Enforce role-based access and ownership checks (no IDOR) in `rental-service` and `books-api`.
4. Perform an AI-assisted security flaw hunt and document verified suggestions in `AI-USAGE.md`.
5. Expand JUnit 5 unit test coverage for `FeeCalculator`, `ChargePolicy` strategies, and core `Booking` rules.
