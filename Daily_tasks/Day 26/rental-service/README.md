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
        controller   VehicleController
        service      VehicleService
        repository   VehicleRepository
        model        Vehicle

    src/main/resources
        application.yml
        application-dev.yml
        application-prod.yml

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

| Method | Path | Description |
|--------|------|-------------|
| GET | /api/vehicles | Active vehicles |
| GET | /api/vehicles/{id} | One vehicle |
| GET | /api/vehicles/{id}/quote?days=n | Rental amount and late fee per day |
| GET | /api/settings | Active profiles and bound rental settings |
| GET | /actuator/health | Health status |

Errors are returned as problem details: 404 for an unknown vehicle, 400 for a booking length outside the profile limit.

## Auto-configuration Report

Start the application with the --debug flag to print the conditions evaluation report (positive matches, negative matches, unconditional classes). In dev the same data is available at /actuator/conditions.

## Git

Branch: day-26-spring-boot-fundamentals
Commit: day-26: spring-boot-fundamentals
