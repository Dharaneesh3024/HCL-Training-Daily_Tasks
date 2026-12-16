# Rental Service

First domain service for the car rental project, built with Spring Boot 3.3.5 and Java 17. It exposes the vehicle catalogue and rental quotes, with settings externalised per profile.

## Starters

- spring-boot-starter-web
- spring-boot-starter-actuator
- spring-boot-starter-validation
- spring-boot-devtools (runtime, optional)
- spring-boot-configuration-processor (optional)
- spring-boot-starter-test (test)

## Project Structure

    com.dharan.rentalservice
        RentalServiceApplication
        config       RentalProperties
        controller   VehicleController, MaintenanceController
        exception    GlobalExceptionHandler
        validation   ValidPlate, PlateValidator
        service      VehicleService, MaintenanceService
        repository   VehicleRepository
        mapper       VehicleMapper
        dto          VehicleRequest, VehiclePatch, VehicleResponse,
                     MaintenanceBlockRequest, MaintenanceBlockResponse
        model        Vehicle, MaintenanceBlock

    src/main/resources
        application.yml
        application-dev.yml
        application-prod.yml

    error-samples.md

    postman
        rental-service.postman_collection.json

## Externalised Settings

Bound to the record RentalProperties with @ConfigurationProperties(prefix = "rental") and validated at startup.

| Property | Meaning | dev | prod |
|----------|---------|-----|------|
| rental.max-booking-days | Longest booking allowed for a quote | 7 | 30 |
| rental.late-fee-factor | Late fee multiplier on the daily rate | 1.0 | 1.5 |
| rental.support-email | Contact shown when a booking is refused | dev-support@localhost | support@carrental.example |

## Profiles

| | dev | prod |
|---|-----|------|
| Port | 8080 | 8090 |
| Actuator endpoints | health, info, env, configprops, beans, conditions, mappings | health, info |
| Health details | always | never |
| App log level | DEBUG | INFO |

The default active profile is dev. Use --spring.profiles.active=prod or SPRING_PROFILES_ACTIVE=prod to switch.

## Endpoints

| Method | URL | Description | Status codes |
|--------|-----|-------------|--------------|
| GET | /api/v1/vehicles | Active vehicles, optional query category, branch | 200 |
| GET | /api/v1/vehicles/{id} | One vehicle | 200, 404 |
| POST | /api/v1/vehicles | Create a vehicle, Location header returned | 201, 400, 409 |
| PUT | /api/v1/vehicles/{id} | Replace a vehicle | 200, 400, 404, 409 |
| PATCH | /api/v1/vehicles/{id} | Change only the fields sent | 200, 400, 404, 409 |
| DELETE | /api/v1/vehicles/{id} | Delete a vehicle | 204, 404 |
| GET | /api/v1/vehicles/{id}/maintenance-blocks | Maintenance blocks of a vehicle | 200, 404 |
| POST | /api/v1/vehicles/{id}/maintenance-blocks | Block a vehicle for maintenance, Location header returned | 201, 400, 404, 409, 422 |
| DELETE | /api/v1/vehicles/{id}/maintenance-blocks/{blockId} | Remove a block | 204, 404 |
| GET | /api/v1/vehicles/{id}/quote?days=n | Rental amount and late fee per day | 200, 400, 404 |
| GET | /api/v1/settings | Active profiles and bound rental settings | 200 |
| GET | /actuator/health | Health status | 200 |

Vehicles are held in memory and five are loaded at startup. A repeated plate returns 409. A maintenance block that overlaps an existing one returns 409 and one that ends before it starts returns 422. A booking length outside the profile limit returns 400.

## Validation and Errors

- VehicleRequest and VehiclePatch: plate must match the registration format such as TN01AB1234 (custom @ValidPlate), model, category and branch must not be blank and have length limits, dailyRate between 1 and 100000.
- MaintenanceBlockRequest: dates are required and must be valid ISO dates, reason must not be blank (max 200 characters).
- GlobalExceptionHandler extends ResponseEntityExceptionHandler, so every error comes back as a ProblemDetail (application/problem+json) with an errors array of field and message for validation failures.
- Malformed JSON, bad dates, wrong types and missing query parameters return 400. Business rules return 404, 409 or 422. An unexpected exception returns a generic 500 with no internal details.

error-samples.md shows a sample body for each case.

## Postman Collection

postman/rental-service.postman_collection.json holds 35 requests with a status code test on each. The create request stores the new id from the Location header for the update and delete requests. The baseUrl variable is http://localhost:8080.

## Auto-configuration Report

Start the application with the --debug flag to print the conditions evaluation report (positive matches, negative matches, unconditional classes). In dev the same data is available at /actuator/conditions.

## Git

Branch: day-30-validation-error-handling
Commit: day-30: validation-error-handling
