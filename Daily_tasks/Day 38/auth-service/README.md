# Auth Service

Authentication service for the car rental project, built with Spring Boot 3.3.5 and Java 17. It stores users, roles, hashed refresh tokens and revoked access token IDs in MySQL, verifies passwords with BCrypt, validates bearer tokens with `JwtAuthenticationFilter` (`OncePerRequestFilter`), and issues signed HS256 JWT access and refresh tokens.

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
        security     SecurityConfig, JwtAuthenticationFilter, JsonSecurityHandlers
        repository   AppUserRepository, RefreshTokenRepository, RevokedTokenRepository
        model        AppUser, Role, RefreshToken, RevokedToken
        dto          LoginRequest, RefreshRequest, LogoutRequest, TokenResponse,
                     UserResponse, CreateUserRequest
        exception    GlobalExceptionHandler

    src/main/resources
        application.yml
        db/migration
            V1__create_users.sql
            V2__seed_users.sql
            V3__create_token_tables.sql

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
- V3__create_token_tables.sql: refresh_tokens (SHA-256 token_hash, user_id, expires_at, revoked) and revoked_tokens (jti, expires_at, revoked_at).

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
| POST | /api/auth/refresh | public (valid refresh token required) |
| POST | /api/auth/logout | valid access token (optional refreshToken body) |
| GET | /api/auth/me | valid access token |
| GET | /api/users | ADMIN |
| POST | /api/users | ADMIN |

Login and refresh return:

```json
{
  "accessToken": "<jwt>",
  "refreshToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 300,
  "refreshExpiresIn": 604800
}
```

## Tokens

- **Access token (5 minutes)**: HS256 JWT with `iss: auth-service`, `sub: username`, `jti` (UUID), `iat`, `exp`, `token_type: "access"`, `roles`, and `customerId` for customer users.
- **Refresh token (7 days)**: HS256 JWT with `iss: auth-service`, `sub: username`, `jti`, `iat`, `exp`, and `token_type: "refresh"`. Only its SHA-256 hash is stored in `refresh_tokens`. Calling `/api/auth/refresh` revokes the old refresh token and issues a new pair (rotation).
- **Logout revocation**: Calling `/api/auth/logout` stores the access token's `jti` in `revoked_tokens` and revokes the provided refresh token so neither can be reused.
- The signing secret comes from the `JWT_SECRET` environment variable (same default shared with `rental-service`).

## Security

- `JwtAuthenticationFilter` extends `OncePerRequestFilter` and validates the `Authorization: Bearer` header on every protected request: verifies signature and expiry with `NimbusJwtDecoder`, requires `token_type == "access"`, rejects revoked `jti` values, and populates the `SecurityContext` with `ROLE_` authorities.
- Passwords are stored as BCrypt hashes.
- `/api/users` is restricted to `ADMIN` by URL rule and `@PreAuthorize`.
- Missing, malformed, tampered, expired, wrong-type, or revoked tokens return `401 Unauthorized` as `application/problem+json`. Insufficient roles return `403 Forbidden`.
- Sessions are stateless and CSRF is disabled.

## Tests

- `AuthControllerTest`: BCrypt hashes, 5-minute access + 7-day refresh issuance, refresh token rotation, rejecting access/garbage tokens on refresh, logout revocation of both access and refresh tokens, tampered token rejection, refresh-as-access rejection, expired token rejection, ADMIN-only rules, and user creation.

## Postman Collection

`postman/auth-service.postman_collection.json` holds 13 requests covering login, token validation, tampered/garbage/wrong-type rejection, refresh rotation, logout revocation, and admin user listing. The `baseUrl` variable is `http://localhost:8081`.
