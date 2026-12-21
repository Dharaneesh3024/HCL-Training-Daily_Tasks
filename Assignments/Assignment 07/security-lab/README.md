# Security Lab

Spring Boot 3.3.5 REST service secured with Spring Security and JWT. Java 17, jjwt 0.12.6. Test credentials only.

## Project Structure

    com.dharan.securitylab
        SecurityLabApplication
        config       SecurityConfig, JwtProperties
        security     JwtService, JwtAuthenticationFilter, SecurityErrorHandler,
                     RefreshTokenStore, UserDirectory
        controller   AuthController, ResourceController
        dto          LoginRequest, RefreshRequest, TokenResponse
        exception    ApiExceptionHandler

    docs
        security-flow.png
        security-notes.md
        security-review.md

    postman
        security-lab.postman_collection.json

## Test Credentials

| Username | Password | Role |
|----------|----------|------|
| admin | Admin@123 | ADMIN |
| student | Student@123 | STUDENT |

## Endpoints

| Method | URL | Access | Status codes |
|--------|-----|--------|--------------|
| POST | /api/auth/login | public | 200, 400, 401 |
| POST | /api/auth/refresh | public, needs a valid refresh token | 200, 400, 401 |
| POST | /api/auth/logout | public | 204, 400 |
| GET | /api/public/info | public | 200 |
| GET | /api/profile | any signed-in user | 200, 401 |
| GET | /api/student/marks | STUDENT | 200, 401, 403 |
| GET | /api/admin/users | ADMIN | 200, 401, 403 |

## Security Configuration

- Stateless: no HTTP session, no form login, no basic auth. CSRF is disabled because tokens travel in the Authorization header.
- JwtAuthenticationFilter runs before UsernamePasswordAuthenticationFilter and verifies signature, issuer and expiry on each request.
- URL rules in SecurityConfig, checked in this order: /error, /api/auth/** and /api/public/** open, /api/admin/** needs ADMIN, /api/student/** needs STUDENT, everything else needs a signed-in user.
- Passwords are stored as BCrypt hashes.
- Access token: HS256, 15 minutes, carries issuer, subject, roles, issued-at and expiry.
- Refresh token: random 256-bit value, 7 days, stored as a SHA-256 hash, single use with rotation, deleted on logout.
- 401 and 403 are returned as problem details (application/problem+json) with no stack traces.

| Property | Default | Meaning |
|----------|---------|---------|
| jwt.secret | test value, override with JWT_SECRET | HMAC key, at least 32 characters |
| jwt.issuer | security-lab | required in every token |
| jwt.access-minutes | 15 | access token lifetime |
| jwt.refresh-days | 7 | refresh token lifetime |

## Documents

| File | Content |
|------|---------|
| docs/security-flow.png | Sequence diagram: login, protected request, token expiry and refresh |
| docs/security-notes.md | Flow explained, endpoint and role matrix, token expiry, signature validation, refresh token risks |
| docs/security-review.md | Sample configuration with 11 weaknesses and fixes, and the checklist for this project |

## Endpoint Tests

- SecurityFlowTest: 15 MockMvc tests covering the public endpoint, missing token, wrong password, blank login, both roles on both protected areas, forged payload, token signed with another key, expired token, refresh rotation and logout.
- postman/security-lab.postman_collection.json: 18 requests, each with a status code test. Login requests save the tokens into collection variables used by the later requests. The baseUrl variable is http://localhost:8080.
