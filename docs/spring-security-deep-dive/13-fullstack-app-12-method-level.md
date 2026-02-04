# FullStack App 12 — Method Level Security (Backend) (`spring-boot-app-12-method-level`)

## What this application demonstrates

This module demonstrates **method-level authorization** in Spring Security.

It builds on the JWT fullstack module (stateless JWT + filters), and adds:

- Enabling method-level security with `@EnableMethodSecurity`
- Securing:
  - controller methods using `@PostAuthorize`
  - repository methods using `@PreAuthorize`
- Using multiple method-security annotation families:
  - Spring’s `@PreAuthorize` / `@PostAuthorize`
  - JSR-250 (`@RolesAllowed`) and Spring `@Secured` (enabled, even if not used everywhere)

The key lesson is:

- URL rules (in `SecurityFilterChain`) are not the only way to enforce authorization.
- You can enforce authorization at the **method boundary** (controller/service/repository).

## Module location

- `FullStack Projects/spring-boot-angular-03-section-12-method-level/backend/spring-boot-app-12-method-level`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-security`
- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa` + `mysql-connector-j`
- `io.jsonwebtoken:jjwt-*` (`0.12.5`)

This matches the JWT module because this module still uses JWT filters in the security config.

## Configuration (`application.properties`)

Similar to previous fullstack modules:

- MySQL datasource (`springsecurity2` default)
- Security logs `TRACE` (non-prod)
- Session timeout exists but the security config is **stateless** in non-prod.

## Where method security is enabled

File:

- `src/main/java/com/org/SpringSecurityApplication.java`

Key annotations:

- `@EnableWebSecurity`
- `@EnableMethodSecurity(jsr250Enabled = true, securedEnabled = true)`

Meaning:

- Method security is enabled for:
  - `@PreAuthorize` / `@PostAuthorize` (enabled by default)
  - JSR-250 annotations like `@RolesAllowed` (`jsr250Enabled=true`)
  - Spring `@Secured` (`securedEnabled=true`)

This makes method-level annotations effective across the application.

## Security configuration overview (HTTP-level)

### Non-prod `SecurityConfig`

File:

- `src/main/java/com/org/config/nonprod/SecurityConfig.java`

Key aspects:

- **Stateless session**:
  - `SessionCreationPolicy.STATELESS`
- JWT + filter chain:
  - `JWTTokenValidatorFilter` before `BasicAuthenticationFilter`
  - `JWTTokenGeneratorFilter` after `BasicAuthenticationFilter`
- CORS:
  - allows `http://localhost:4200`
  - exposes `Authorization` header
- CSRF:
  - uses cookie-based repository
  - ignores `/contact`, `/register`, `/apiLogin`

Endpoint rules:

- `/myLoans` is only `authenticated()` at the HTTP layer
  - the stricter authorization is pushed to method-level annotations (see below)

### Prod `SecurityConfigProd`

File:

- `src/main/java/com/org/config/prod/SecurityConfigProd.java`

In prod profile, the config resembles the earlier session-based style (`SessionCreationPolicy.ALWAYS`).

## Method-level security in this module

### 1) Repository-level authorization (`@PreAuthorize`)

File:

- `src/main/java/com/org/repository/LoanRepository.java`

Annotation:

- `@PreAuthorize("hasRole('USER')")` on `findByCustomerIdOrderByStartDtDesc(...)`

What this means:

- Even if an HTTP request reaches the controller, the repository call will fail unless the current `Authentication` has `ROLE_USER`.

Why this is important:

- It protects the data access boundary.
- It prevents accidental exposure if a controller/service forgets to apply checks.

### 2) Controller-level post-authorization (`@PostAuthorize`)

File:

- `src/main/java/com/org/controller/LoansController.java`

Endpoint:

- `GET /myLoans?id=<customerId>`

Annotation:

- `@PostAuthorize("hasRole('USER')")`

How `@PostAuthorize` differs from `@PreAuthorize`:

- `@PreAuthorize` checks *before* executing the method.
- `@PostAuthorize` checks *after* executing the method.

In this specific method:

- The repository is already protected by `@PreAuthorize`, so the call will be blocked early for non-USER roles.
- The `@PostAuthorize` still demonstrates that Spring can also enforce a check after method execution.

## End-to-end request flow (JWT + method security)

### Flow A: JWT-protected call to `/myLoans`

1. Client sends `GET /myLoans?id=...` with `Authorization: <jwt>`.
2. `JWTTokenValidatorFilter` validates the token and populates the `SecurityContext`.
3. HTTP security checks `/myLoans` and requires only `authenticated()`.
4. `LoansController#getLoanDetails(...)` executes.
5. Repository method `findByCustomerIdOrderByStartDtDesc(...)` executes only if `@PreAuthorize("hasRole('USER')")` passes.
6. After controller returns, `@PostAuthorize("hasRole('USER')")` is evaluated.

If the user is not `ROLE_USER`:

- The repository call fails first (pre-authorization), typically resulting in an access denied error.

## How to run / verify

Prerequisites:

- MySQL configured.
- Frontend (Angular) running at `http://localhost:4200`.

Suggested checks:

- Obtain a JWT (same approach as the JWT module).
- Call:
  - `GET /myLoans?id=<id>`
- Verify:
  - with `ROLE_USER` token -> succeeds
  - without `ROLE_USER` token -> fails due to method security

## What to look for in logs

With `TRACE`:

- JWT validation filter runs before Basic auth
- Method security decisions (access denied) when `ROLE_USER` is missing
