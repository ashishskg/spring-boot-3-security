# Backend App 10 — Custom Filters (`spring-boot-app-10-custom-filters`)

## What this application demonstrates

This module demonstrates **how to plug custom servlet filters into Spring Security’s filter chain** and why ordering matters.

It builds on earlier modules (CORS + CSRF cookie strategy, role-based rules, custom 401/403 responses), and adds:

- Registering filters:
  - **before** `BasicAuthenticationFilter`
  - **at** the position of `BasicAuthenticationFilter`
  - **after** `BasicAuthenticationFilter`
- A filter that performs **request pre-validation** before authentication
- Filters that log “authentication in progress” and log the authenticated user’s authorities after authentication

This module is primarily about learning:

- **Where** Spring Security does authentication (Basic auth happens in `BasicAuthenticationFilter`).
- **What data** is available to filters at different points in the chain.

## Module location

- `Backend Projects/spring-boot-app-10-custom-filters`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-security`
- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa` + `mysql-connector-j`
  - DB-backed domain model and registration flow.

## Configuration (`application.properties`)

- Uses a MySQL datasource (default db name `springsecurity2`).
- `spring.profiles.active=default` and imports `application_prod.properties`.
- Security logs default to `TRACE`.
- Session timeout defaults to `1m`.

## Spring Security configuration

This module contains both profile variants:

- `com.org.config.nonprod.SecurityConfig` (`@Profile("!prod")`)
- `com.org.config.prod.SecurityConfigProd` (`@Profile("prod")`)

Functionally, both are extremely similar; they mainly exist to keep the pattern consistent.

### Core security settings

#### Session + security context

- `requireExplicitSave(false)`
- `SessionCreationPolicy.ALWAYS`

#### CORS

- Allows `http://localhost:4200`
- Allows all methods/headers
- `allowCredentials=true`

#### CSRF

- Uses `CookieCsrfTokenRepository.withHttpOnlyFalse()`
- Uses a `CsrfTokenRequestAttributeHandler`
- Adds `CsrfCookieFilter` **after** `BasicAuthenticationFilter`

#### Authorization rules

Active rules (role-based):

- `/myAccount` -> `hasRole("USER")`
- `/myBalance` -> `hasAnyRole("USER", "ADMIN")`
- `/myLoans` -> `hasRole("USER")`
- `/myCards` -> `hasRole("USER")`
- `/user` -> `authenticated()`
- public:
  - `/notices`, `/contact`, `/error`, `/register`, `/invalidSession`

#### Authentication mechanisms

- Form login enabled (defaults).
- HTTP Basic enabled with custom entry point:
  - `CustomBasicAuthenticationEntryPoint`
- Custom access denied handling:
  - `CustomAccessDeniedHandler`

## The custom filters (what they do, and where they run)

The important part of this module is these lines in `SecurityConfig`:

- `.addFilterBefore(new RequestValidationBeforeFilter(), BasicAuthenticationFilter.class)`
- `.addFilterAt(new AuthoritiesLoggingAtFilter(), BasicAuthenticationFilter.class)`
- `.addFilterAfter(new AuthoritiesLoggingAfterFilter(), BasicAuthenticationFilter.class)`
- `.addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)`

### 1) `RequestValidationBeforeFilter` (BEFORE authentication)

File:

- `com.org.filter.RequestValidationBeforeFilter`

Type:

- plain servlet `Filter`

Registered:

- **before** `BasicAuthenticationFilter`

Core behavior:

- Reads the `Authorization` header.
- If it looks like HTTP Basic (`Authorization: Basic ...`):
  - decodes `base64(username:password)`
  - extracts the username portion
  - rejects requests if the username contains `"test"` (case-insensitive)
    - sets response status `400` and returns early

What this teaches:

- You can reject a request **before** Spring Security even attempts to authenticate.
- This can be used for:
  - input validation
  - blocklists
  - rate limiting hooks
  - tenant enforcement

Important nuance:

- This filter only runs its validation when an `Authorization` header is present and is Basic.
- It does not validate form login requests.

### 2) `AuthoritiesLoggingAtFilter` (AT authentication)

File:

- `com.org.filter.AuthoritiesLoggingAtFilter`

Type:

- plain servlet `Filter`

Registered:

- **at** `BasicAuthenticationFilter`

Behavior:

- Logs:
  - `"Authentication Validation is in progress"`

What “at” means:

- You are effectively placing a filter at the same ordering position as `BasicAuthenticationFilter`.
- This is a learning tool: depending on how Spring composes the chain, you may see this filter run around the time Basic auth is happening.

### 3) `AuthoritiesLoggingAfterFilter` (AFTER authentication)

File:

- `com.org.filter.AuthoritiesLoggingAfterFilter`

Type:

- plain servlet `Filter`

Registered:

- **after** `BasicAuthenticationFilter`

Behavior:

- Reads `Authentication` from `SecurityContextHolder.getContext().getAuthentication()`.
- If present, logs:
  - username
  - authorities

What this teaches:

- After authentication has completed, the `SecurityContext` is populated.
- That means filters later in the chain can make decisions based on:
  - authenticated principal
  - roles/authorities

### 4) `CsrfCookieFilter` (force CSRF token materialization)

File:

- `com.org.filter.CsrfCookieFilter`

Type:

- `OncePerRequestFilter`

Registered:

- **after** `BasicAuthenticationFilter`

Behavior:

- Reads the `CsrfToken` request attribute.
- Calls `csrfToken.getToken()` to force lazy token creation.

Why it exists:

- When using `CookieCsrfTokenRepository`, the CSRF token is often created lazily.
- For SPA apps, you often want a CSRF cookie to be present early.

## End-to-end request flow (with filter ordering)

### Flow A: HTTP Basic request with blocked username

1. Client calls `GET /myAccount` with `Authorization: Basic ...`.
2. `RequestValidationBeforeFilter` runs first.
3. If username contains `test`:
   - response is set to `400`
   - chain stops; Spring Security authentication is never attempted.

### Flow B: HTTP Basic request with acceptable username

1. `RequestValidationBeforeFilter` allows the request.
2. `AuthoritiesLoggingAtFilter` logs “in progress”.
3. `BasicAuthenticationFilter` authenticates the user.
4. `AuthoritiesLoggingAfterFilter` reads `SecurityContext` and logs user authorities.
5. Authorization rules apply (role checks).

### Flow C: CSRF cookie bootstrap for browser clients

1. Client calls a public endpoint like `GET /notices`.
2. CSRF machinery creates/loads token repository.
3. `CsrfCookieFilter` forces token creation.
4. Response includes CSRF cookie.

## How to run / verify

Prerequisites:

- MySQL configured with the expected schema/data for this module.

Suggested checks:

- Hit a public endpoint (`/notices`) and observe CSRF cookie behavior.
- Hit a protected endpoint (`/myAccount`) without credentials:
  - expect `401` JSON via `CustomBasicAuthenticationEntryPoint`
- Hit a protected endpoint with HTTP Basic for a username containing `test`:
  - expect `400` from `RequestValidationBeforeFilter`
- Hit a protected endpoint with valid credentials:
  - expect success and observe logs from both logging filters.

## What to look for in logs

Because this module is about filter ordering, pay attention to:

- The order of log lines between:
  - `AuthoritiesLoggingAtFilter`
  - Spring Security’s Basic auth processing
  - `AuthoritiesLoggingAfterFilter`
- TRACE logs showing which filters ran for a request
