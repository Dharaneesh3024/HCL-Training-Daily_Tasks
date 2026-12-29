# Day 38 - JWT Authentication

Stateless JWT authentication with short-lived access tokens (5 minutes), refresh token rotation (7 days), revocation on logout, `OncePerRequestFilter` validation, and ownership checks across domain services.

## Structure

- `auth-service/` — Issues HS256 access and refresh JWTs, validates requests via `JwtAuthenticationFilter` (`OncePerRequestFilter`), handles `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout`, and `/api/auth/me`.
- `rental-service/` — Resource server verifying HS256 JWTs and enforcing customer ownership (`@bookingAccess.ownsCustomer` and `@bookingAccess.ownsBooking`) on booking creation, retrieval, listing, and cancellation.
- `books-api/` — Domain service enforcing member/loan ownership (`@loanAccess.ownsMember` and `@loanAccess.ownsLoan`).
- `auth-flow.mmd` — Standalone Mermaid sequence diagram of the authentication lifecycle.

## Auth Flow Sequence Diagram

```mermaid
sequenceDiagram
    autonumber
    actor Client
    participant Filter as JwtAuthenticationFilter
    participant Auth as Auth Service (/api/auth)
    participant DB as MySQL (authdb)
    participant Rental as Rental Service (/api/v1)

    Client->>Auth: POST /api/auth/login (username, password)
    Auth->>DB: Load user & verify BCrypt hash
    Auth->>DB: Save SHA-256 hash of refresh token
    Auth-->>Client: 200 OK (accessToken 5m, refreshToken 7d)

    Client->>Filter: GET /api/auth/me (Authorization: Bearer accessToken)
    Filter->>Filter: Verify HS256 signature, exp, token_type=access
    Filter->>DB: Check jti not in revoked_tokens
    Filter->>Auth: Forward with JwtAuthenticationToken
    Auth-->>Client: 200 OK

    Client->>Rental: GET /api/v1/customers/1/bookings (Bearer accessToken)
    Rental->>Rental: Verify JWT & @bookingAccess.ownsCustomer(1)
    Rental-->>Client: 200 OK (own) / 403 Forbidden (other customer)

    Client->>Filter: GET /api/auth/me (tampered or expired JWT)
    Filter-->>Client: 401 Unauthorized (problem+json)

    Client->>Auth: POST /api/auth/refresh (refreshToken)
    Auth->>DB: Validate hash, revoke old token, save new hash
    Auth-->>Client: 200 OK (new accessToken 5m, new refreshToken 7d)

    Client->>Auth: POST /api/auth/logout (Bearer accessToken, refreshToken)
    Auth->>DB: Store access jti in revoked_tokens & revoke refresh token
    Auth-->>Client: 204 No Content

    Client->>Filter: GET /api/auth/me (revoked accessToken)
    Filter-->>Client: 401 Unauthorized
```

## Token Lifetimes

| Token | Lifetime | Storage | Claims |
|---|---|---|---|
| Access JWT | 5 minutes (`300s`) | Stateless; `jti` recorded in `revoked_tokens` on logout | `iss`, `sub`, `jti`, `iat`, `exp`, `token_type: "access"`, `roles`, optional `customerId` |
| Refresh JWT | 7 days (`604800s`) | SHA-256 hash stored in `refresh_tokens`, rotated on refresh | `iss`, `sub`, `jti`, `iat`, `exp`, `token_type: "refresh"` |

## Postman Tests

- `auth-service/postman/auth-service.postman_collection.json`
- `rental-service/postman/rental-service.postman_collection.json`
- `books-api/postman/books-api.postman_collection.json`
