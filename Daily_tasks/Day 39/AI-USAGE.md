# AI-USAGE.md

## Day 39 - AI Integration (Security)

### Scope reviewed

Reviewed the actual `SecurityFilterChain` and JWT configuration classes from the Day 38 services:

- `Day 38/auth-service/src/main/java/com/dharan/authservice/security/SecurityConfig.java`
- `Day 38/rental-service/src/main/java/com/dharan/rentalservice/security/SecurityConfig.java`
- `Day 38/books-api/src/main/java/com/dharan/booksapi/security/SecurityConfig.java`

### Prompt used

```
Review these Spring Boot 3.3 SecurityFilterChain configurations for security flaws:
auth-service, rental-service, and books-api. Check permitAll rules, CSRF, session policy,
secret handling, CORS, token validation, error handling, and ownership/IDOR protection.
```

### Suggestions reviewed and verified

| # | Service | AI Suggestion | Verification | Decision |
|---|---|---|---|---|
| 1 | All 3 | "Re-enable CSRF because `.csrf(AbstractHttpConfigurer::disable)` is risky." | Checked session policy: all 3 services use `SessionCreationPolicy.STATELESS` with `Authorization: Bearer` headers (or HTTP Basic in `books-api`) and no cookies. Re-enabling CSRF would break stateless API clients without mitigating any cookie-based attack. | **Rejected** — justified for stateless APIs. |
| 2 | `auth-service` | "Remove the default dev secret in `application.yml` so production cannot start with a known key." | Verified `jwt.secret: ${JWT_SECRET:car-rental-dev-shared-secret-0123456789}`. If `JWT_SECRET` is accidentally omitted in prod, the app silently signs JWTs with a value committed in git. | **Accepted (prod hardening)** — require `JWT_SECRET` via env var with no fallback in production profile and validate length >= 32 bytes. |
| 3 | `auth-service` | "Verify `JwtAuthenticationFilter` skips only login/refresh and rejects revoked or wrong-type tokens." | Verified `shouldNotFilter` skips only `/api/auth/login` and `/api/auth/refresh`. `doFilterInternal` checks HS256 signature, `exp`, `token_type == "access"`, and `revokedTokens.existsById(jti)`. | **Already handled** — confirmed in `AuthControllerTest`. |
| 4 | `rental-service` | "Swagger UI and `/v3/api-docs/**` are `permitAll()`; restrict them in production." | Verified `SecurityConfig` permits `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html` in all profiles. Acceptable for dev/testing, unnecessary attack surface in prod. | **Accepted (prod hardening)** — disable Swagger endpoints under the `prod` profile (`springdoc.api-docs.enabled: false`). |
| 5 | `rental-service` | "Ensure `GET /api/v1/vehicles/*/bookings/*` and `POST .../cancel` cannot be abused for IDOR." | Verified both endpoints are protected by `@PreAuthorize("hasAnyRole('ADMIN', 'STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsBooking(#vehicleId, #bookingId))")`. `SecurityMatrixTest` confirms customer 2 receives `403 Forbidden` on customer 1's booking. | **Already handled** — confirmed in code and tests. |
| 6 | `rental-service` | "Validate `token_type == 'access'` on the resource server, not just in `auth-service`." | Verified `rental-service`'s `SecurityConfig` uses default `NimbusJwtDecoder` without checking `token_type`. A valid signed refresh token sent to `rental-service` would pass signature and expiry checks (though it lacks `roles`, so it would get `403` rather than `200`). Adding an explicit `token_type` validator gives a cleaner `401`. | **Accepted (defense in depth)** — add a `DelegatingOAuth2TokenValidator` rejecting non-access tokens. |
| 7 | `books-api` | "Replace `httpBasic` with JWT Bearer authentication so credentials aren't sent on every request." | Verified `books-api` still uses `.httpBasic(...)` from earlier labs, while `auth-service` and `rental-service` already moved to JWTs. Over HTTPS it works, but migrating to JWT aligns all services and enables token expiry/revocation. | **Noted as next step** — kept HTTP Basic for backwards compatibility with Day 37/38 lab tests. |
| 8 | `books-api` | "Check ownership enforcement on `/api/v1/members/**` and `/api/v1/loans/**`." | Verified URL rules allow `USER` and `ADMIN`, and `LoanController` enforces `@PreAuthorize("hasRole('ADMIN') or @loanAccess.ownsMember(#memberId)")` and `@loanAccess.ownsLoan(#id)` on all 4 endpoints. | **Already handled**. |
| 9 | `books-api` | "CORS origin `http://localhost:3000` is hard-coded." | Verified `corsConfigurationSource()` hard-codes `http://localhost:3000` with explicit methods and headers (no wildcard `*` with credentials). Safe for local dev, should be externalised for deployment. | **Accepted (prod hardening)** — move allowed origins to a config property. |
| 10 | All 3 | "Add `anyRequest().authenticated()` instead of `anyRequest().denyAll()`." | Checked: `anyRequest().denyAll()` is strictly safer because any newly added endpoint fails closed until explicitly authorised. | **Rejected** — keep default-deny. |

### Result

- **10 suggestions reviewed**: 2 rejected (false positives for this architecture), 3 already handled in Day 38, 4 accepted as production/defense-in-depth improvements, 1 noted as a future migration.
- All 3 services already follow default-deny (`anyRequest().denyAll()`), stateless sessions, BCrypt password hashing, structured `application/problem+json` error responses, and method-level ownership checks.

### Notes on using AI for security review

- AI reviews catch real gaps (like fallback dev secrets and missing `token_type` validation on resource servers), **and** produce generic false positives (telling every Spring Security app to turn CSRF back on even when stateless).
- Every suggestion has to be verified against the actual filter chain, session policy, and tests rather than applied blindly.
