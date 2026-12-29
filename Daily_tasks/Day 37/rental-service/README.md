# Rental Service

First domain service for the car rental project, built with Spring Boot 3.3.5 and Java 17. It exposes the vehicle catalogue and rental quotes, with settings externalised per profile. Data is stored in MySQL through Spring Data JPA and the schema is created by Flyway migrations.

## Starters

- spring-boot-starter-web
- spring-boot-starter-security
- spring-boot-starter-oauth2-resource-server
- spring-boot-starter-actuator
- spring-boot-starter-validation
- spring-boot-starter-data-jpa
- flyway-core and flyway-mysql
- mysql-connector-j (runtime)
- spring-boot-devtools (runtime, optional)
- spring-boot-configuration-processor (optional)
- spring-boot-starter-test and spring-security-test (test)

## Project Structure

    com.dharan.rentalservice
        RentalServiceApplication
        config       RentalProperties, OpenApiConfig
        security     SecurityConfig, JsonSecurityHandlers, BookingAccess
        controller   VehicleController, MaintenanceController, BookingController,
                     BranchController
        exception    GlobalExceptionHandler
        validation   ValidPlate, PlateValidator
        service      VehicleService, MaintenanceService, BookingService,
                     BranchService, Paging
        repository   VehicleRepository, BranchRepository, MaintenanceBlockRepository,
                     BookingRepository, CustomerRepository
        mapper       VehicleMapper
        dto          VehicleRequest, VehiclePatch, VehicleResponse,
                     MaintenanceBlockRequest, MaintenanceBlockResponse,
                     BookingRequest, BookingResponse, BranchResponse, PageResponse
        model        Vehicle, Branch, MaintenanceBlock, Booking, Customer,
                     BookingStatus (JPA entities)

    src/main/resources
        application.yml
        application-dev.yml
        application-prod.yml
        db/migration
            V1__create_schema.sql
            V2__add_vehicle_category.sql
            V3__seed_data.sql
            V4__add_bookings.sql
            V5__seed_customers.sql

    openapi.json
    error-samples.md

    postman
        rental-service.postman_collection.json

## Database

| Setting | Value |
|---------|-------|
| Database | MySQL 8, schema rentaldb (created if missing) |
| Credentials | DB_USERNAME and DB_PASSWORD environment variables, default root / root |
| Connection URL | DB_URL environment variable overrides the default (used for prod) |
| Schema management | Flyway, hibernate ddl-auto is validate |
| Tests | schema rentaldb_test, each test rolls back |

The schema comes from the Day 19 car rental design (branch, vehicle, maintenance_block).

Migrations:

- V1__create_schema.sql: branch, vehicle and maintenance_block tables with unique plate and branch name, rate check, date check (to_date after from_date) and foreign keys. Deleting a vehicle cascades to its maintenance blocks.
- V2__add_vehicle_category.sql: adds the category column and an index on it.
- V3__seed_data.sql: five branches, 24 vehicles (23 active) and six maintenance blocks.
- V4__add_bookings.sql: version column on vehicle, customer and booking tables (end after start, status check, foreign keys, index on vehicle and dates).
- V5__seed_customers.sql: five customers.

Flyway records applied migrations in flyway_schema_history, so they run once and data stays in MySQL across restarts.

## Repositories

- BranchRepository: findByNameIgnoreCase
- VehicleRepository (JpaRepository):
  - existsByPlateIgnoreCase and existsByPlateIgnoreCaseAndIdNot
  - searchActive(category, branch), a JPQL @Query with join fetch and optional parameters, used by GET /api/v1/vehicles
- MaintenanceBlockRepository:
  - findByVehicleIdOrderByStartDate
  - findByIdAndVehicleId
  - existsByVehicleIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual, the overlap check

Services run in transactions, entities stay internal and controllers return DTOs through VehicleMapper.

## Relationships

- Branch 1 - n Vehicle: Vehicle owns the foreign key (@ManyToOne, LAZY), Branch.vehicles is the inverse side (mappedBy) with no cascade.
- Vehicle 1 - n Booking n - 1 Customer: Booking owns both foreign keys, both LAZY.
- Vehicle 1 - n MaintenanceBlock stays a plain vehicle_id column with ON DELETE CASCADE in the database.

## Pagination and Sorting

GET /api/v1/vehicles takes page (from 0), size (1 to 50, default 10), sortBy (id, model, category, dailyRate, branch) and dir (asc, desc) next to the category and branch filters. GET /api/v1/vehicles/{id}/bookings takes the same parameters with sortBy id, startDate or rentalAmount. Responses hold content, page, size, totalElements and totalPages. Bad values return 400.

## N+1

- GET /api/v1/branches shows vehicleCount per branch. A plain findAll plus branch.getVehicles().size() runs one query per branch, so BranchRepository.findAllWithVehicles uses left join fetch and loads everything in one query.
- The vehicle page uses join fetch on the branch with a separate count query: two statements per page.
- NPlusOneTest counts statements with Hibernate statistics: the lazy loop runs more than one query per branch, the fetch join runs exactly one, a vehicle page runs exactly two.

## Booking Flow, Transactions and Locking

BookingService.create runs in one transaction: it loads the vehicle with a lock that bumps its @Version (OPTIMISTIC_FORCE_INCREMENT), checks the customer, the date range, maintenance blocks and existing confirmed bookings, then saves the booking priced at daily rate times days.

Two requests for the same vehicle at the same moment both pass the overlap checks, but only one can commit the version bump. The loser is rolled back, its booking is never stored, and it gets 409. The booking table also has a check that end_date is after start_date. A cancelled booking frees its dates.

| Test | Proves |
|------|--------|
| BookingConcurrencyTest.onlyOneOfManyRequestsGetsTheSameDates | four threads, same vehicle and dates, exactly one booking row |
| BookingConcurrencyTest.staleVersionIsRejected | saving a stale Vehicle throws the optimistic lock exception |
| NPlusOneTest | the statement counts above |
| VehicleControllerTest booking tests | pricing, overlap 409, cancel frees dates, maintenance 409, unknown customer 422 |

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

The default active profile is dev. Tests run with the dev and test profiles together, the test profile points to the rentaldb_test schema. To switch to prod use --spring.profiles.active=prod or SPRING_PROFILES_ACTIVE=prod to switch.

## Endpoints

| Method | URL | Description | Status codes |
|--------|-----|-------------|--------------|
| GET | /api/v1/vehicles | Page of active vehicles, optional category, branch, page, size, sortBy, dir | 200, 400 |
| GET | /api/v1/vehicles/{id} | One vehicle | 200, 404 |
| POST | /api/v1/vehicles | Create a vehicle, Location header returned | 201, 400, 409, 422 |
| PUT | /api/v1/vehicles/{id} | Replace a vehicle | 200, 400, 404, 409, 422 |
| PATCH | /api/v1/vehicles/{id} | Change only the fields sent | 200, 400, 404, 409, 422 |
| DELETE | /api/v1/vehicles/{id} | Delete a vehicle | 204, 404 |
| GET | /api/v1/vehicles/{id}/maintenance-blocks | Maintenance blocks of a vehicle | 200, 404 |
| POST | /api/v1/vehicles/{id}/maintenance-blocks | Block a vehicle for maintenance, Location header returned | 201, 400, 404, 409, 422 |
| DELETE | /api/v1/vehicles/{id}/maintenance-blocks/{blockId} | Remove a block | 204, 404 |
| GET | /api/v1/vehicles/{id}/bookings | Page of bookings of a vehicle | 200, 400, 404 |
| POST | /api/v1/vehicles/{id}/bookings | Book a vehicle, Location header returned | 201, 400, 404, 409, 422 |
| POST | /api/v1/vehicles/{id}/bookings/{bookingId}/cancel | Cancel a booking | 200, 404, 409 |
| GET | /api/v1/branches | Branches with vehicle counts | 200 |
| GET | /api/v1/vehicles/{id}/quote?days=n | Rental amount and late fee per day | 200, 400, 404 |
| GET | /api/v1/settings | Active profiles and bound rental settings | 200 |
| GET | /actuator/health | Health status | 200 |

The branch field takes a branch name such as Chennai Central, an unknown name returns 422. A repeated plate returns 409. A maintenance block that overlaps an existing one returns 409 and one whose end date is not after its start date returns 422. A booking length outside the profile limit returns 400.

## Security

The service is an OAuth2 resource server. It accepts the HS256 JWT issued by auth-service (POST http://localhost:8081/api/auth/login) and checks the signature with the shared secret in the JWT_SECRET environment variable (a development default is set in application.yml, the same one auth-service uses). The roles claim becomes ROLE_ADMIN, ROLE_STAFF or ROLE_CUSTOMER and the customerId claim identifies the customer behind a CUSTOMER token.

| Endpoint | CUSTOMER | STAFF | ADMIN |
|----------|----------|-------|-------|
| GET vehicles, vehicle quote, branches | yes | yes | yes |
| POST, PUT, PATCH vehicles | 403 | yes | yes |
| DELETE vehicle | 403 | 403 | yes |
| Maintenance blocks (list, add, remove) | 403 | yes | yes |
| POST booking | own customerId only | any customer | any customer |
| List or cancel bookings | 403 | yes | yes |
| GET /api/v1/settings and /actuator/** except health and info | 403 | settings only | yes |
| Swagger UI, /v3/api-docs, /actuator/health, /actuator/info | public | public | public |
| Any other path | 403 | 403 | 403 |

- URL rules are in SecurityConfig. The booking ownership rule is a @PreAuthorize on BookingController.create that calls the BookingAccess bean to compare the customerId claim with the request body.
- A missing, malformed, expired or wrongly signed token returns 401. A valid token without the needed role or ownership returns 403. Both are application/problem+json, written by JsonSecurityHandlers. AccessDeniedException from @PreAuthorize is mapped in GlobalExceptionHandler so it is not turned into a 500.
- Sessions are stateless and CSRF is disabled because requests carry the token in the Authorization header and no cookies are used.
- SecurityMatrixTest checks every role against each group of endpoints. JwtTokenTest signs real tokens and checks a valid one, a wrong secret, an expired token and an unknown role. VehicleControllerTest runs as a mock ADMIN.

## API Documentation

Documented with springdoc-openapi (OpenAPI 3.0).

| What | Where |
|------|-------|
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Spec from the running app | http://localhost:8080/v3/api-docs |
| Spec file | openapi.json |

- Every endpoint has a summary, parameter descriptions and examples, and every response code it can return.
- Request and response fields carry descriptions and examples through @Schema on the DTO records.
- Error responses are shared components in OpenApiConfig (ValidationFailed, BadRequest, NotFound, Conflict and so on). Each has named problem detail examples and is referenced from the endpoints with @ApiResponse.
- openapi.json passes openapi-spec-validator.
- Swagger UI and the api-docs endpoint are switched off in the prod profile.

## Validation and Errors

- VehicleRequest and VehiclePatch: plate must match the registration format such as TN01AB1234 (custom @ValidPlate), model, category and branch must not be blank and have length limits, dailyRate between 1 and 100000 with at most two decimals. Length limits match the column sizes (model 50, branch 60).
- MaintenanceBlockRequest: dates are required and must be valid ISO dates, reason must not be blank (max 100 characters).
- GlobalExceptionHandler extends ResponseEntityExceptionHandler, so every error comes back as a ProblemDetail (application/problem+json) with an errors array of field and message for validation failures.
- Malformed JSON, bad dates, wrong types and missing query parameters return 400. Business rules return 404, 409 or 422. An unexpected exception returns a generic 500 with no internal details.

error-samples.md shows a sample body for each case.

## Postman Collection

postman/rental-service.postman_collection.json holds 83 requests with a status code test on each. Bearer auth with {{adminToken}} is set on the collection. The first four requests log in against auth-service (authUrl, http://localhost:8081) and store adminToken, staffToken, customerToken and customer2Token. The 29 requests whose names start with Auth: override the token per request to check 401 and 403 cases. The create request stores the new id from the Location header for the update and delete requests. The baseUrl variable is http://localhost:8080.

## Auto-configuration Report

Start the application with the --debug flag to print the conditions evaluation report (positive matches, negative matches, unconditional classes). In dev the same data is available at /actuator/conditions.

## Git

Branch: day-37-authentication-authorization
Commit: day-37: authentication-authorization
