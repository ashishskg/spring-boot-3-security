# FullStack App 08 — CORS + CSRF (Backend) (`spring-boot-app-08-cors-csrf`)

## What this application demonstrates

This module is the backend part of the first full-stack example (Angular + Spring Boot).

It demonstrates:

- How to configure **CORS** so a browser SPA (Angular) can call the backend
- How to keep **CSRF protection enabled** while still being SPA-friendly
  - CSRF token stored in a cookie (`CookieCsrfTokenRepository`)
  - a filter that forces token generation (`CsrfCookieFilter`)
- How to combine:
  - cookie-based sessions (`SessionCreationPolicy.ALWAYS`)
  - CSRF cookies (for mutating requests)
  - authentication (form login / HTTP Basic)
- Public vs authenticated endpoint separation
- A simple registration flow (`POST /register`) and a “current user” endpoint (`GET /user`)

## Module location

- `FullStack Projects/spring-boot-angular-01-section-08-cors-csrf/backend/spring-boot-app-08-cors-csrf`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
- `spring-boot-starter-security`
- `spring-boot-starter-data-jpa`
- `mysql-connector-j` (runtime)

## Configuration (`application.properties` and `application_prod.properties`)

### `application.properties` (default/non-prod)

Highlights:

- MySQL datasource (default db name: `springsecurity2`)
- Security logging: `TRACE`
- Session timeout: `1m`
- Imports `application_prod.properties`

### `application_prod.properties`

Activated only when `prod` profile is active.

Highlights:

- Security logging: `ERROR`
- Session timeout: `2m`

## Controllers and endpoints

This module follows the same “banking” endpoint style as several backend-only modules.

Authenticated endpoints:

- `GET /myAccount`
- `GET /myBalance`
- `GET /myLoans`
- `GET /myCards`
- `GET /user`

Public endpoints:

- `GET /notices`
- `GET /contact`
- `POST /register`
- `/error`
- `/invalidSession`

### `UserController`

File:

- `src/main/java/com/org/controller/UserController.java`

Endpoints:

- `POST /register`
  - encodes password
  - sets `createDt`
  - saves `Customer`
- `GET /user`
  - returns the persisted `Customer` record for the authenticated principal

## Data layer

### `Customer` entity

File:

- `src/main/java/com/org/model/Customer.java`

Key fields:

- `email` (used as username)
- `pwd` (write-only in JSON via `@JsonProperty(WRITE_ONLY)`)
- `role`
- `createDt` (ignored in JSON)

### `CustomerRepository`

File:

- `src/main/java/com/org/repository/CustomerRepository.java`

Key query:

- `findByEmail(String email)`

## Spring Security configuration

There are two profile variants:

- Non-prod: `com.org.config.nonprod.SecurityConfig` (`@Profile("!prod")`)
- Prod: `com.org.config.prod.SecurityConfigProd` (`@Profile("prod")`)

They are largely identical, with one important prod difference: CSRF ignoring rules.

### 1) Session and security context

Both configs use:

- `securityContext(requireExplicitSave(false))`
- `sessionCreationPolicy(SessionCreationPolicy.ALWAYS)`

Meaning:

- The app is session-oriented and will create a session even for anonymous requests.
- This is commonly used when integrating with a browser SPA that may use cookies.

### 2) CORS configuration (Angular integration)

Both configs set a `CorsConfigurationSource` that:

- allows origin: `http://localhost:4200`
- allows methods: `*`
- allows headers: `*`
- allows credentials: `true`

This combination is typical when:

- Angular runs on `localhost:4200`
- The backend is on a different origin
- Cookies/sessions are used (credentials must be allowed)

### 3) CSRF configuration (cookie-based)

Non-prod:

- Enables CSRF with:
  - `CookieCsrfTokenRepository.withHttpOnlyFalse()`
  - `CsrfTokenRequestAttributeHandler`
- Adds filter:
  - `addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)`

Prod:

- Uses the same cookie-based approach, but also:
  - `ignoringRequestMatchers("/contact", "/register")`

Interpretation:

- The cookie-based repository stores CSRF tokens in a cookie readable by JavaScript (`HttpOnly=false`).
- The SPA can read the cookie and send the token back in a header on mutating requests.

### 4) `CsrfCookieFilter`

File:

- `src/main/java/com/org/filter/CsrfCookieFilter.java`

Behavior:

- Reads the `CsrfToken` request attribute.
- Calls `csrfToken.getToken()` to force lazy token creation.

Why this matters:

- Without explicitly reading the token, Spring may not create/write the CSRF cookie on every request.
- This filter makes it easier for the SPA to reliably receive a CSRF cookie.

### 5) Authorization rules

Configured endpoints:

- Authenticated:
  - `/myAccount`, `/myBalance`, `/myLoans`, `myCards`, `/user`
- Public:
  - `/notices`, `/contact`, `/error`, `/register`, `/invalidSession`

Nuance:

- The matcher contains `"myCards"` without a leading `/` in both configs. Confirm runtime matching via `TRACE` logs if needed.

### 6) Authentication mechanisms and error handling

Both configs enable:

- `formLogin(Customizer.withDefaults())`
- `httpBasic(...)` with a custom entry point
- a custom access denied handler

This provides consistent JSON behavior for `401` and `403` responses.

## End-to-end request flows (SPA perspective)

### Flow A: initial request to obtain CSRF cookie

1. Angular calls a public endpoint like `GET /notices`.
2. Spring Security applies CSRF configuration.
3. `CsrfCookieFilter` forces token creation.
4. Response includes a CSRF cookie.

### Flow B: register user

1. Angular posts `POST /register`.
2. In non-prod, CSRF is enforced (so the SPA should include CSRF token header).
3. In prod, `/register` is explicitly ignored for CSRF.
4. Backend encodes password and stores the user.

### Flow C: authenticated API calls

1. Client authenticates (form login or HTTP Basic).
2. Calls protected endpoints such as `/myAccount`.
3. If not authenticated:
  - `401` (custom entry point)
4. If authenticated:
  - `200` response from controller.

## How to run / verify

Prerequisites:

- MySQL configured as per `spring.datasource.*`.
- Angular app running on `http://localhost:4200`.

Suggested checks:

- From browser dev tools, confirm:
  - CORS allows Angular requests
  - CSRF cookie is present after an initial GET
- Try calling:
  - `GET /notices` (public)
  - `POST /register` (public, but CSRF considerations apply)
  - `GET /user` (requires authentication)

## What to look for in logs

With `org.springframework.security=TRACE` (non-prod):

- CORS decisions
- CSRF token generation and cookie writes
- Which endpoints are treated as authenticated vs permitAll
