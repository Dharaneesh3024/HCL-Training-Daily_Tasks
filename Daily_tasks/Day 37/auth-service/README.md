# Auth Service

Authentication service for the car rental project, built with Spring Boot 3.3.5 and Java 17. It stores users and roles in MySQL, checks passwords with BCrypt and issues signed JWT access tokens that the rental service verifies.

## Starters

- spring-boot-starter-web
- spring-boot-starter-security
- spring-boot-starter-oauth2-resource-server
- spring-boot-starter-validation
- spring-boot-starter-data-jpa
- flyway-core and flyway-mysql
- mysql-connector-j (runtime)
- spring-boot-starter-test and spring-security-test (test)

## Project Structure

    com.dharan.authservice
        AuthServiceApplication
        controller   AuthController, UserController
        service      TokenService, UserService, DbUserDetailsService
        security     SecurityConfig, JsonSecurityHandlers
        repository   AppUserRepository
        model        AppUser, Role
        dto          LoginRequest, TokenResponse, UserResponse, CreateUserRequest
        exception    GlobalExceptionHandler

    src/main/resources
        application.yml
        db/migration
            V1__create_users.sql
            V2__seed_users.sql

    postman
        auth-service.postman_collection.json

## Database

| Setting | Value |
|---------|-------|
| Database | MySQL 8, schema authdb (created if missing) |
| Credentials | DB_USERNAME and DB_PASSWORD environment variables, default root / root |
| Schema management | Flyway, hibernate ddl-auto is validate |
| Tests | schema authdb_test, each test rolls back |

- V1__create_users.sql: app_users (unique username, BCrypt password_hash, enabled, optional customer_id) and user_roles with a check on the role names.
- V2__seed_users.sql: four users with BCrypt hashes.

## Users and Roles

Roles: ADMIN, STAFF, CUSTOMER. A CUSTOMER user is linked to a customer of the rental service through customer_id.

| User | Password | Role | customerId |
|------|----------|------|------------|
| admin | Admin@123 | ADMIN | none |
| staff | Staff@123 | STAFF | none |
| arun | Arun@123 | CUSTOMER | 1 |
| divya | Divya@123 | CUSTOMER | 2 |

These are test credentials only.

## Endpoints

| Method | Path | Access |
|--------|------|--------|
| POST | /api/auth/login | public |
| GET | /api/auth/me | any valid token |
| GET | /api/users | ADMIN |
| POST | /api/users | ADMIN |

Login takes {"username", "password"} and returns {"accessToken", "tokenType": "Bearer", "expiresIn": 3600}.

## Tokens

- HS256 JWT built with NimbusJwtEncoder. Claims: iss auth-service, sub username, iat, exp (60 minutes), roles (list of role names) and customerId for customer users.
- The signing secret comes from the JWT_SECRET environment variable. A development default is in application.yml and the same value is the default in rental-service, so both services must run with the same JWT_SECRET.
- Tokens are verified in this service with NimbusJwtDecoder and the roles claim is mapped to ROLE_ authorities.

## Security

- Passwords are stored as BCrypt hashes (BCryptPasswordEncoder). Login goes through the AuthenticationManager with DbUserDetailsService, so disabled users cannot log in.
- /api/users is restricted to ADMIN by the URL rule and by @PreAuthorize on UserController.
- A wrong username or password, a missing, malformed or expired token returns 401. A valid token without the ADMIN role returns 403. Both are application/problem+json, written by JsonSecurityHandlers. Login failures are mapped in GlobalExceptionHandler.
- Sessions are stateless and CSRF is disabled because requests carry the token in the Authorization header and no cookies are used.
- User responses never include the password hash.

## Validation and Errors

- LoginRequest: username and password must not be blank.
- CreateUserRequest: username 3 to 50 characters, password 8 to 72 characters, at least one role.
- Duplicate usernames return 409. Errors use ProblemDetail (application/problem+json).

## Tests

- AuthControllerTest: BCrypt hashes, login success and failure, token claims, expired and garbage tokens, the ADMIN-only rules and user creation.

## Postman Collection

postman/auth-service.postman_collection.json holds 19 requests with a status code test on each. The four login requests store adminToken, staffToken, customerToken and customer2Token. The baseUrl variable is http://localhost:8081.

## Git

Branch: day-37-authentication-authorization
Commit: day-37: authentication-authorization
