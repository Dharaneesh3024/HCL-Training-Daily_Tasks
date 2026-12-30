# Sprint 3 Demo Notes — `rental-service` Swagger Walkthrough

- **Swagger UI**: `http://localhost:8080/swagger-ui.html` (active profile: `dev`)
- **OpenAPI Spec**: `http://localhost:8080/v3/api-docs`
- **Duration**: 5 minutes

## Demo Sequence

| Time | Endpoint | What to Show | Expected Status |
|---|---|---|---|
| 0:00–0:30 | `GET /actuator/health` & `GET /api/v1/settings` | Service health and profile-bound `RentalProperties` (`maxBookingDays: 7`, `lateFeeFactor: 1.0` in `dev`). | `200 OK` |
| 0:30–1:00 | `GET /api/v1/branches` | Returns 5 seeded branches with `vehicleCount` fetched in a single `left join fetch` query (no N+1). | `200 OK` |
| 1:00–1:45 | `GET /api/v1/vehicles?category=SUV&page=0&size=5&sortBy=dailyRate&dir=asc` | Filtered, paginated, sorted page of active vehicles (`PageResponse`). | `200 OK` |
| 1:45–2:30 | `POST /api/v1/vehicles` → `GET` → `PATCH` → `DELETE` | Create vehicle (`Location` header), trigger duplicate plate (`409`) and invalid plate (`400`), partial update with `PATCH`, delete (`204`). | `201`, `409`, `400`, `200`, `204` |
| 2:30–3:00 | `GET /api/v1/vehicles/1/quote?days=3` | Returns calculated `rentalAmount` and `lateFeePerDay` rounded to 2 decimals; `days=20` hits profile limit (`400`). | `200`, `400` |
| 3:00–3:45 | `GET` / `POST` / `DELETE /api/v1/vehicles/1/maintenance-blocks` | Add maintenance block (`201`), show overlapping block rejected (`409`) and `endDate <= startDate` rejected (`422`), remove block (`204`). | `200`, `201`, `409`, `422`, `204` |
| 3:45–4:45 | `POST /api/v1/vehicles/1/bookings` → `GET` → `POST .../cancel` | Create booking (`201`), repeat same dates to prove overlap protection (`409`), cancel booking (`200`) to free dates again. | `201`, `409`, `200` |

## Sample Payloads

**Create vehicle (`POST /api/v1/vehicles`)**

```json
{
  "plate": "TN09ZZ0001",
  "model": "Tata Nexon",
  "category": "SUV",
  "branch": "Chennai Central",
  "dailyRate": 2800,
  "active": true
}
```

**Create booking (`POST /api/v1/vehicles/1/bookings`)**

```json
{
  "customerId": 1,
  "startDate": "2029-06-01",
  "endDate": "2029-06-03"
}
```

**Create maintenance block (`POST /api/v1/vehicles/1/maintenance-blocks`)**

```json
{
  "startDate": "2029-05-01",
  "endDate": "2029-05-03",
  "reason": "Scheduled service"
}
```

## Q&A Notes

**Q1: How do you prevent two users from booking the same vehicle for overlapping dates at the exact same time?**
- `BookingService.create(...)` runs inside a single `@Transactional` method and loads the `Vehicle` with `OPTIMISTIC_FORCE_INCREMENT` locking (`@Version`). Both concurrent requests may pass the overlap query, but only one can commit the version bump; the second rolls back and returns `409 Conflict`. Covered by `BookingConcurrencyTest`.

**Q2: How did you avoid N+1 queries on branch and vehicle listings?**
- `BranchRepository.findAllWithVehicles()` uses `left join fetch` so branch counts load in 1 query. `VehicleRepository.searchActive(...)` uses `join fetch` with a separate count query so each page runs exactly 2 queries. Verified with Hibernate statistics in `NPlusOneTest`.
