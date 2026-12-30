# Day 35 - Project Build Day (Service 1)

Consolidation and layer-by-layer code review of `rental-service` (Service 1) before adding authentication in Day 37.

## Structure

- `rental-service/` — Complete Service 1 based on `Day 33/rental-service` with review fixes applied (`VehicleService` currency rounding in `quote`, `MaintenanceService` using `VehicleRepository.existsById`).
- [CODE_REVIEW.md](CODE_REVIEW.md) — Layer-by-layer review checklist against Concept Mandate rows 5–6 and resolved review findings.

## Running

```bash
cd rental-service
mvn test
```
