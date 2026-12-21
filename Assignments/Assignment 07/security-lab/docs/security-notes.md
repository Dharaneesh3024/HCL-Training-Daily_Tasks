# Security Notes

Test credentials only. Nothing here is a real account or a real secret.

| Username | Password | Role |
|----------|----------|------|
| admin | Admin@123 | ADMIN |
| student | Student@123 | STUDENT |

## 1. Login to Protected Request Flow

The diagram is in security-flow.png. The same flow in words:

1. The client sends the username and password to the public endpoint POST /api/auth/login.
2. AuthenticationManager loads the user from UserDirectory and compares the password with the stored BCrypt hash. A wrong password gives 401 with the same message whether the user exists or not.
3. JwtService creates an access token signed with HS256. The token carries the issuer, the username (sub), the roles, the issue time (iat) and the expiry (exp).
4. RefreshTokenStore creates a random 256-bit refresh token and keeps only its SHA-256 hash with the user, roles and expiry.
5. The client receives both tokens and sends the access token in the Authorization: Bearer header on every protected request.
6. JwtAuthenticationFilter runs before the authorization check. It verifies the signature, the issuer and the expiry. Anything wrong ends the request with 401.
7. A valid token becomes an Authentication in the security context with authorities such as ROLE_ADMIN. No HTTP session is created, so every request must carry its own token.
8. The authorization rules compare the role with the URL. A role that is not allowed gets 403.
9. When the access token expires the client calls POST /api/auth/refresh with the refresh token and receives a new pair. The old refresh token stops working.

## 2. Endpoints and Roles

| Endpoint | Access |
|----------|--------|
| POST /api/auth/login, /api/auth/refresh, /api/auth/logout | public |
| GET /api/public/info | public |
| GET /api/profile | any signed-in user |
| GET /api/student/marks | STUDENT only |
| GET /api/admin/users | ADMIN only |

Roles are strict. An admin token does not open /api/student/marks and a student token does not open /api/admin/users. The rules are in SecurityConfig and enforced on the server, never in the client.

## 3. Token Expiry

- The access token lives 15 minutes (jwt.access-minutes). The exp claim is checked on every request, and an expired token gets 401 with the detail Access token expired so the client knows to refresh.
- A short life limits the damage of a stolen token, because the server cannot recall a JWT that is already issued. After logout or a role change the old access token stays valid until it expires.
- The refresh token lives 7 days (jwt.refresh-days) and is checked against the store, not against a signature.
- Trade-off: a shorter access token is safer but means more refresh calls. A longer one is convenient but gives an attacker a longer window.

## 4. Signature Validation

- A JWT is header.payload.signature. The signature is HMAC-SHA256 over the first two parts using the server secret.
- On every request the filter recomputes the signature and compares it. Changing even one character of the payload, for example turning the role STUDENT into ADMIN, makes the signatures differ and the request is rejected with 401.
- The key is built with Keys.hmacShaKeyFor, which rejects secrets shorter than 256 bits, and jwt.secret must be at least 32 characters (checked at startup).
- jjwt only accepts the algorithm that matches the key and refuses unsigned tokens, so the alg none and algorithm confusion tricks do not work.
- The issuer is required, so a token signed with the same secret by a different service is not accepted.
- The secret must come from the environment (JWT_SECRET). The default in application.yml is a test value for local use only. Anyone who knows the secret can mint tokens for any role.

## 5. Refresh Token Risks

| Risk | Why it matters | What this project does | Still missing |
|------|----------------|------------------------|---------------|
| Theft | A refresh token is a long-lived credential. Whoever holds it can keep getting access tokens for days | Random 256-bit value, stored only as a SHA-256 hash, so a leaked store does not reveal tokens | Browser storage choice is up to the client. An HttpOnly Secure SameSite cookie is safer than localStorage |
| Replay | A copied token can be used again | Single use. Each refresh consumes the token and issues a new one (rotation) | If an old token is replayed after rotation, the whole token family should be revoked. Here it is only rejected |
| No revocation | Users need a way to end a session | POST /api/auth/logout deletes the refresh token | The access token already issued still works until it expires |
| Long life | A 7 day token stays dangerous for a week | Fixed expiry checked on every use | No absolute session limit and no device binding |
| Lost on restart | Tokens are held in memory | Nothing | A real system stores them in a database or Redis |
| Stale roles | Roles are copied into the refresh session | New access tokens carry the roles from login time | Roles should be reloaded from the user store on refresh |
