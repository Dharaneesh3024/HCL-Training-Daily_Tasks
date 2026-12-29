# Day 39 - AI Integration (Security)

Flaw Hunt and AI-assisted security review for Spring Security and JWT configurations.

## Contents

- [flaw-hunt-report.md](flaw-hunt-report.md) — Flaw Hunt report covering 3 AI-generated security configurations, all planted flaws identified with severity, and their fixed replacements.
- [AI-USAGE.md](AI-USAGE.md) — Security review of the project's actual `SecurityFilterChain` classes across `auth-service`, `rental-service`, and `books-api`, with each suggestion verified.
- `fixed-configs/` — Standalone fixed Java reference implementations corresponding to the 3 flaw hunt configurations:
  - `Config1FixedSecurity.java`
  - `Config2FixedJwtService.java`
  - `Config3FixedBookingController.java`

## Checklist Covered

- Overly broad `permitAll()` rules
- CSRF disabled without stateless justification
- Hard-coded signing secrets and weak keys
- Missing JWT expiration (`exp`) validation
- Tokens and credentials leaked into logs
- Missing ownership checks (IDOR)
- Default-deny (`anyRequest().denyAll()`) and role separation
