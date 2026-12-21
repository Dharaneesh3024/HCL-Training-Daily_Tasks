# Security Review

## Part A. Sample Configuration Under Review

This is a typical configuration found in tutorials. It is shown for review only and is not used in this project.

    1   @Configuration
    2   public class SampleSecurityConfig {
    3
    4       private static final String SECRET = "secret123";
    5
    6       @Bean
    7       public SecurityFilterChain chain(HttpSecurity http) throws Exception {
    8           http.csrf(csrf -> csrf.disable())
    9               .cors(cors -> cors.configurationSource(request -> {
    10                  CorsConfiguration config = new CorsConfiguration();
    11                  config.setAllowedOrigins(List.of("*"));
    12                  config.setAllowedMethods(List.of("*"));
    13                  config.setAllowedHeaders(List.of("*"));
    14                  return config;
    15              }))
    16              .authorizeHttpRequests(auth -> auth
    17                  .requestMatchers("/api/**").permitAll()
    18                  .requestMatchers("/api/admin/**").hasRole("ADMIN")
    19                  .requestMatchers("/h2-console/**").permitAll()
    20                  .anyRequest().authenticated())
    21              .headers(headers -> headers.frameOptions(frame -> frame.disable()));
    22          return http.build();
    23      }
    24
    25      @Bean
    26      public PasswordEncoder encoder() {
    27          return NoOpPasswordEncoder.getInstance();
    28      }
    29
    30      public String createToken(String user, String role) {
    31          return Jwts.builder()
    32                  .setSubject(user)
    33                  .claim("role", role)
    34                  .signWith(SignatureAlgorithm.HS256, SECRET)
    35                  .compact();
    36      }
    37
    38      public String createRefreshToken(String user) {
    39          return Jwts.builder()
    40                  .setSubject(user)
    41                  .setExpiration(new Date(System.currentTimeMillis() + 365L * 24 * 3600 * 1000))
    42                  .signWith(SignatureAlgorithm.HS256, SECRET)
    43                  .compact();
    44      }
    45  }

## Part B. Weaknesses Found

| No | Lines | Weakness | Impact | Fix |
|----|-------|----------|--------|-----|
| 1 | 4, 34 | Hard-coded, short, guessable secret | Anyone who reads the code or guesses the key can sign tokens for any user and role | Read a random secret of 256 bits or more from the environment or a vault and rotate it |
| 2 | 31-35 | Access token has no expiry | A stolen token works forever and cannot be recalled | Add exp, about 15 minutes, and check it on every request |
| 3 | 17-18 | permitAll on /api/** is listed before the admin rule, and the first matching rule wins | The admin rule is never reached, so every API including admin ones is public | Order rules from most specific to least specific and end with anyRequest().authenticated() |
| 4 | 26-27 | NoOpPasswordEncoder keeps passwords in plain text | One database leak exposes every password | Use BCrypt or Argon2 with a per-password salt |
| 5 | 9-14 | CORS allows every origin, method and header | Any website can call the API from a visitor's browser | List the exact trusted origins, methods and headers |
| 6 | 19, 21 | H2 console is open and frame protection is disabled | Anyone can reach the database console and clickjacking becomes possible | Remove the console outside local development and keep X-Frame-Options |
| 7 | 38-44 | Refresh token is a 1 year JWT, not stored, not rotated | A leaked token gives a year of access and there is no way to revoke it | Use a random opaque token, hash it in a store, expire in days, rotate on every use and delete on logout |
| 8 | 30-35 | Role is copied into the token and no issuer or audience is set | Tokens from another service using the same key would be accepted | Set and require iss and aud, and keep the role list small |
| 9 | whole file | No login throttling, no lockout, no audit log | Passwords can be guessed at full speed and attacks leave no trace | Rate limit the login endpoint, lock or delay after repeated failures and log security events |
| 10 | whole file | No HTTPS requirement | Tokens travel in clear text on the network | Terminate TLS, redirect HTTP and send HSTS |
| 11 | 8 | CSRF disabled without saying why | Safe only when tokens are sent in a header and no cookies authenticate the user | Keep it disabled for a header-token API and say so. Enable it if tokens move into cookies |

## Part C. Review Checklist for This Project

| Area | Check | Status |
|------|-------|--------|
| Secrets | Signing secret read from the environment, at least 256 bits | Partly. Read from JWT_SECRET, a test default exists in application.yml |
| Secrets | No real credentials in source | Done. Test accounts only |
| Passwords | Stored with a slow salted hash | Done. BCrypt |
| Passwords | Same error for unknown user and wrong password | Done |
| Tokens | Access token has a short expiry | Done. 15 minutes |
| Tokens | Signature, issuer and expiry checked on every request | Done |
| Tokens | Forged or unsigned token rejected | Done. Covered by tests |
| Tokens | Access token can be revoked before expiry | Not done. Needs a deny list or a very short life |
| Refresh | Random, hashed at rest, single use, expires | Done |
| Refresh | Reuse of an old token revokes the whole family | Not done |
| Refresh | Stored in a durable store | Not done. In memory only |
| Authorization | Public, signed-in, ADMIN and STUDENT rules tested | Done |
| Authorization | Rules ordered specific to general, default is authenticated | Done |
| Authorization | Checks on the server, not the client | Done |
| Sessions | Stateless, no server session | Done |
| CSRF | Disabled only because tokens use a header | Done and documented |
| Errors | 401 and 403 as JSON problem details, no stack traces | Done |
| Input | Login body validated | Done |
| Transport | HTTPS enforced, HSTS | Not done. Local HTTP only |
| Abuse | Rate limiting and lockout on login | Not done |
| CORS | Restricted to known origins | Not done. No browser client yet |
| Headers | Default Spring Security headers kept | Done |
| Monitoring | Failed logins and denied access logged | Not done |
| Dependencies | Libraries kept up to date and scanned | Not done |
