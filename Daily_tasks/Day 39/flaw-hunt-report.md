# Flaw Hunt Report

## Day 39 - AI Integration (Security)

Review of 3 AI-generated Spring Security / JWT configurations to identify and fix common security flaws before merging.

### Summary

| Config | Area | Flaws Found | Flaws Fixed |
|---|---|---|---|
| Config 1 | `SecurityFilterChain` & Password/CORS setup | 5 | 5 |
| Config 2 | JWT signing, expiry, & logging | 4 | 4 |
| Config 3 | Endpoint authorization & ownership (IDOR) | 4 | 4 |
| **Total** | | **13** | **13** |

---

## Config 1 - AI-Generated `SecurityFilterChain`

### Flawed Code

```java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(request -> {
                CorsConfiguration c = new CorsConfiguration();
                c.setAllowedOrigins(List.of("*"));
                c.setAllowedMethods(List.of("*"));
                c.setAllowCredentials(true);
                return c;
            }))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/**").permitAll()
                .requestMatchers("/actuator/**").permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance();
    }
}
```

### Flaws Found

| # | Severity | Category | Problem | Fix |
|---|---|---|---|---|
| 1 | Critical | `permitAll()` too broad | `/api/**` and `/actuator/**` are open to unauthenticated callers, exposing domain APIs and sensitive operational endpoints (`/actuator/env`, `/actuator/heapdump`). | Permit only `/api/auth/login`, `/api/auth/refresh`, `/actuator/health/**`, and `/actuator/info`; restrict `/actuator/**` to `ADMIN` and use role rules plus `anyRequest().denyAll()`. |
| 2 | High | CSRF disabled without reason | CSRF is disabled while `.formLogin(...)` uses session cookies, leaving state-changing endpoints vulnerable to cross-site request forgery. | Use `SessionCreationPolicy.STATELESS` with Bearer JWTs and no cookies, where disabling CSRF is justified. |
| 3 | Critical | Plaintext passwords | `NoOpPasswordEncoder` stores and compares passwords in clear text. | Replace with `BCryptPasswordEncoder`. |
| 4 | High | Unsafe CORS | `allowedOrigins("*")` combined with `allowCredentials(true)` exposes authenticated responses to any origin (and is rejected/misconfigured across browsers). | Restrict origins to an explicit allowlist via configuration property, allow only required HTTP methods and headers. |
| 5 | Medium | Missing JSON error handlers | Default form-login redirects return HTML 302s instead of `401`/`403` `ProblemDetail` JSON responses for REST clients. | Configure `exceptionHandling` with `JsonSecurityHandlers` returning `application/problem+json`. |

### Fixed Code

See `fixed-configs/Config1FixedSecurity.java`.

---

## Config 2 - AI-Generated JWT Service

### Flawed Code

```java
@Service
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);
    private static final String SECRET = "secret123";

    public String generateToken(String username, List<String> roles) {
        Key key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
            .setSubject(username)
            .claim("roles", roles)
            .setIssuedAt(new Date())
            .signWith(key, SignatureAlgorithm.HS256)
            .compact();
        log.info("Generated token for {}: {}", username, token);
        return token;
    }

    public Claims parseToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(SECRET.getBytes(StandardCharsets.UTF_8))
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
}
```

### Flaws Found

| # | Severity | Category | Problem | Fix |
|---|---|---|---|---|
| 6 | Critical | Hard-coded secret | Signing secret `"secret123"` is committed in source code; anyone with repository access can forge valid tokens for any role. | Inject secret from environment/property (`${jwt.secret}`) and fail fast at startup if shorter than 32 bytes. |
| 7 | Critical | Weak key | `"secret123"` is only 9 bytes (72 bits), far below the 256-bit (32-byte) minimum for HS256, making brute-force forgery trivial. | Enforce `secretBytes.length >= 32` (256 bits) before constructing `SecretKeySpec`. |
| 8 | High | No expiration | No `exp` claim is set on the JWT, so a leaked token grants permanent access forever. | Set `expiresAt(now.plus(accessLifetime))` (5 minutes), include `jti` for revocation on logout, and require `exp` during decoding. |
| 9 | High | Tokens in logs | `log.info("Generated token for {}: {}", username, token)` writes live bearer credentials to log files/aggregators. | Log only the username and token metadata (`jti`, expiry) at debug level — never the token value itself. |

### Fixed Code

See `fixed-configs/Config2FixedJwtService.java`.

---

## Config 3 - AI-Generated Booking Controller

### Flawed Code

```java
@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @GetMapping("/{bookingId}")
    public BookingResponse getBooking(@PathVariable int bookingId) {
        return service.findById(bookingId);
    }

    @PostMapping
    public BookingResponse createBooking(@RequestBody BookingRequest request) {
        return service.create(request);
    }

    @PostMapping("/{bookingId}/cancel")
    public BookingResponse cancel(@PathVariable int bookingId) {
        return service.cancel(bookingId);
    }

    @GetMapping("/customer/{customerId}")
    public List<BookingResponse> byCustomer(@PathVariable int customerId) {
        return service.findByCustomer(customerId);
    }
}
```

### Flaws Found

| # | Severity | Category | Problem | Fix |
|---|---|---|---|---|
| 10 | Critical | Missing ownership check (IDOR) on read | Any authenticated customer can pass another customer's `bookingId` or `customerId` and read private booking details. | Add `@PreAuthorize("hasAnyRole('ADMIN','STAFF') or (hasRole('CUSTOMER') and @bookingAccess.ownsBooking(#bookingId))")` and `@bookingAccess.ownsCustomer(#customerId)`. |
| 11 | Critical | Missing ownership check (IDOR) on write | `createBooking` trusts `request.customerId()` from the JSON body, and `cancel` cancels any `bookingId` without checking who owns it. | Enforce `@bookingAccess.ownsCustomer(#request.customerId())` on create and `@bookingAccess.ownsBooking(#bookingId)` on cancel. |
| 12 | Medium | Missing input validation | `@RequestBody BookingRequest` lacks `@Valid`, allowing malformed or missing fields straight into the service layer. | Add `@Valid` on `@RequestBody` and return `201 Created` with `Location` header. |
| 13 | Medium | Unbounded collection response | `byCustomer` returns an unpaginated `List<BookingResponse>`, allowing expensive responses and accidental data scraping. | Accept pagination parameters and return `PageResponse<BookingResponse>`. |

### Fixed Code

See `fixed-configs/Config3FixedBookingController.java`.
