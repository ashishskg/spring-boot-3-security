# Backend App 07 — Thymeleaf Customization (`spring-boot-app-07-customization-thymeleaf`)

## What this application demonstrates

Despite the folder name, this module is primarily a **Spring Security customization** module.

It demonstrates:

- Advanced **session management** customization:
  - session fixation protection (`changeSessionId`)
  - invalid session handling (`invalidSessionUrl`)
  - concurrency control (max sessions = 1, and prevent new logins)
- Custom exception handling for APIs:
  - custom `AuthenticationEntryPoint` for `401` responses
  - custom `AccessDeniedHandler` for `403` responses
- Listening to Spring Security authentication events:
  - login success
  - login failure
- Profile-based configuration (`prod` vs `!prod`) and different runtime log levels

Important observation about the “Thymeleaf” part:

- `src/main/resources/templates/` is currently empty in this module.
- So the “customization” here is not implemented as custom HTML login templates; instead it focuses on security behavior and error handling.

## Module location

- `Backend Projects/spring-boot-app-07-customization-thymeleaf`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
  - Controllers/endpoints.
- `spring-boot-starter-security`
  - Spring Security.
- `spring-boot-starter-data-jpa` + `mysql-connector-j`
  - DB-backed user storage (same pattern as earlier DB-based modules).
- `spring-boot-starter-jdbc`
  - JDBC support.

## Configuration (`application.properties` and `application_prod.properties`)

### `application.properties`

Highlights:

- `spring.config.import=application_prod.properties`
- `spring.profiles.active=default`
- `spring.datasource.*` points to MySQL (host/port/name/username/password via env var overrides)
- `logging.level.org.springframework.security=TRACE`
- `server.servlet.session.timeout=${SESSION_TIMEOUT:1m}`

This file is tuned for “learn by observing”:

- short session timeout
- very verbose security logs

### `application_prod.properties`

Highlights:

- Activated only when `prod` profile is enabled:
  - `spring.config.activate.on-profile=prod`
- `logging.level.org.springframework.security=ERROR`
- `server.servlet.session.timeout=${SESSION_TIMEOUT:2m}`

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/org/SpringSecurityApplication.java`

Responsibility:

- Standard Spring Boot application entry point.

### 2) Controllers (endpoints)

The module uses the familiar “demo banking” endpoints:

Authenticated endpoints (as configured in security rules):

- `GET /myAccount`
- `GET /myBalance`
- `GET /myLoans`
- `GET /myCards`

Public endpoints:

- `GET /notices`
- `GET /contact`

Additional public endpoint used by session management:

- `/invalidSession` (permitted in the security config)

Note:

- I did not find an explicit controller method mapped to `/invalidSession` in the files scanned so far. The security config allows it, but the actual handler may be added later or may be served via another mechanism.

### 3) Custom error handling components

These are the main “customization” artifacts of this module.

#### `CustomBasicAuthenticationEntryPoint` (custom 401)

File:

- `src/main/java/com/org/exceptionhandling/CustomBasicAuthenticationEntryPoint.java`

Implements:

- `AuthenticationEntryPoint`

When it runs:

- An unauthenticated request hits a protected resource (missing/invalid credentials).

What it does:

- Sets a custom response header:
  - `Custom-denied-reason: Authorization failed`
- Returns `401 Unauthorized`
- Writes a JSON payload:
  - `timestamp`, `status`, `error`, `message`, `path`

Why it matters:

- Default Spring Security behavior is often browser-oriented (redirects, WWW-Authenticate challenges).
- For APIs, you typically want a clean JSON response. This class demonstrates that.

#### `CustomAccessDeniedHandler` (custom 403)

File:

- `src/main/java/com/org/exceptionhandling/CustomAccessDeniedHandler.java`

Implements:

- `AccessDeniedHandler`

When it runs:

- An authenticated user is present, but access is denied (authorization failure).

What it does:

- Sets a custom response header:
  - `Custom-error-reason: Authentication failed`
- Returns `403 Forbidden`
- Writes a JSON payload:
  - `timestamp`, `status`, `error`, `message`, `path`

Why it matters:

- Separates the “not logged in” case (`401`) from “logged in but not allowed” (`403`).

### 4) Authentication events listener

File:

- `src/main/java/com/org/events/AuthenticationEvents.java`

Annotations:

- `@Component`
- `@EventListener`

Events handled:

- `AuthenticationSuccessEvent`
  - Logs: `Login Successful for the user : <username>`
- `AbstractAuthenticationFailureEvent`
  - Logs: `Login failed for the user : <username> due to : <reason>`

Why it matters:

- This is a clean way to implement cross-cutting behavior:
  - audit logging
  - security monitoring
  - account lockout counters
  - alerting

## Spring Security configuration

This module has two security configurations, selected by profile.

### Non-production config (`!prod`)

File:

- `src/main/java/com/org/config/SecurityConfig.java`

Key features:

#### 1) Session management customization

Configured via `http.sessionManagement(...)`:

- **Session fixation protection**:
  - `.sessionFixation(changeSessionId)`
- **Invalid session handling**:
  - `.invalidSessionUrl("/invalidSession")`
- **Concurrent session control**:
  - `.maximumSessions(1)`
  - `.maxSessionsPreventsLogin(true)`

Interpretation:

- Only 1 concurrent session per user is allowed.
- If a second login happens while a session exists, the new login is prevented (instead of expiring the old session).

#### 2) Authorization rules

- Authenticated:
  - `/myAccount`, `/myBalance`, `/myLoans`, `myCards`
- Permit-all:
  - `/notices`, `/contact`, `/error`, `/register`, `/invalidSession`

Nuance:

- `"myCards"` is missing a leading `/`. Confirm runtime behavior for `/myCards` using `TRACE` logs.

#### 3) CSRF

- Disabled: `csrf(AbstractHttpConfigurer::disable)`

#### 4) Authentication mechanisms

- Form login is enabled with defaults.
- HTTP Basic is enabled, but with a **custom entry point**:
  - `http.httpBasic(httpBasic -> httpBasic.authenticationEntryPoint(new CustomBasicAuthenticationEntryPoint()))`

#### 5) Exception handling customization

The config adds:

- Global `AuthenticationEntryPoint` (custom 401 JSON)
- Global `AccessDeniedHandler` (custom 403 JSON)

Practical effect:

- Even beyond HTTP Basic, the application can produce consistent JSON error responses for security errors.

### Production config (`prod`)

File:

- `src/main/java/com/org/config/prod/SecurityConfigProd.java`

It is very similar, with small differences:

- Uses the same session management configuration.
- Uses the custom basic entry point.
- Sets only the custom `AccessDeniedHandler` explicitly (the global custom `AuthenticationEntryPoint` is commented out in prod).

## End-to-end request flows

### Flow A: invalid session

1. User has a session cookie that is expired or invalid.
2. Session management detects invalid session.
3. User is redirected to `/invalidSession` (as configured by `invalidSessionUrl`).

### Flow B: unauthenticated request to protected endpoint

1. Request to `/myAccount` without valid authentication.
2. Spring Security triggers authentication entry.
3. Custom `AuthenticationEntryPoint` writes a JSON `401` response.

### Flow C: authenticated but forbidden

1. User is authenticated.
2. Authorization decision denies access.
3. Custom `AccessDeniedHandler` writes a JSON `403` response.

### Flow D: login success/failure events

- On success: `AuthenticationSuccessEvent` is published; listener logs success.
- On failure: `AbstractAuthenticationFailureEvent` is published; listener logs failure.

## How to run / verify

Prerequisites:

- MySQL configured as per `spring.datasource.*`.

Suggested checks:

- `GET /notices` without auth
  - Expect: `200 OK`
- `GET /myAccount` without auth
  - Expect: `401` with JSON body and custom header
- Login via form login in browser (defaults)
- Trigger an authorization failure (requires an endpoint with role-based rules; if none exist, you’ll mainly see `401` behavior)
- Observe session behavior:
  - log in twice (two browsers/incognito) and see whether second login is prevented

## What to look for in logs

- In non-prod (`TRACE`): detailed filter chain behavior and auth decisions.
- In prod (`ERROR`): minimal Spring Security logs.
- Application logs show:
  - authentication success and failure events
