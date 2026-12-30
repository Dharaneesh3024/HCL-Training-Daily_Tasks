# Code Review Report — Service 1 (`rental-service`)

## Day 35 - Project Build Day (Consolidation of Module 6)

Layer-by-layer review of `rental-service` against Concept Mandate rows 5–6 (REST API design, validation, error handling, JPA, `@Transactional`, Swagger/OpenAPI).

## Checklist Summary

| Layer | Check | Status |
|---|---|---|
| Controller | Noun-based resource URLs under `/api/v1` | Pass |
| Controller | Correct status codes (`201` + `Location`, `204`, `400`, `404`, `409`, `422`) | Pass |
| Controller | DTOs in and out, JPA entities never exposed | Pass |
| Controller | Collection endpoints paginated (`PageResponse`, size 1–50) | Pass |
| Validation | `@Valid` on request bodies and custom `@ValidPlate` constraint | Pass |
| Errors | Centralized `GlobalExceptionHandler` returning `ProblemDetail` | Pass |
| Service | Constructor injection with `final` fields throughout | Pass |
| Service | `@Transactional` on writes, `@Transactional(readOnly = true)` on reads | Pass |
| Service | Business rules & overlap checks stay in services | Pass |
| Repository / JPA | `open-in-view: false`, `ddl-auto: validate`, Flyway `V1`–`V4` | Pass |
| Repository / JPA | `join fetch` queries avoid N+1 on branch/booking listings | Pass |
| Swagger / OpenAPI | `OpenApiConfig`, `@Operation` / `@ApiResponse`, `openapi.json` | Pass |

## Review Comments & Resolutions

| # | Layer | File | Finding | Resolution | Status |
|---|---|---|---|---|---|
| 1 | Service | `VehicleService.java` | `quote(int id, int days)` returned unscaled `BigDecimal` values from `dailyRate * lateFeeFactor`, which could produce inconsistent decimal places across profiles. | Applied `.setScale(2, RoundingMode.HALF_UP)` to both `rentalAmount` and `lateFeePerDay`. | Resolved |
| 2 | Service | `MaintenanceService.java` | `list`, `create`, and `delete` called `VehicleService.get(vehicleId)` just to verify the vehicle exists, triggering unnecessary entity-to-DTO mapping and service-to-service coupling. | Injected `VehicleRepository` directly and added `requireVehicle(int vehicleId)` using `existsById(vehicleId)`. | Resolved |
| 3 | Config | `application.yml` | Default datasource credentials are fine for local dev; keep `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` supplied via environment variables in shared environments. | Confirmed env-var placeholders are already in place. | Noted |
