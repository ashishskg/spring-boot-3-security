# Backend App 02 — Default Configuration (`spring-boot-app-02-default-configuration`)

## What this application demonstrates

This module is the first step beyond “pure auto-configuration”.

It demonstrates:

- A **custom Spring Security configuration** using an explicit `SecurityFilterChain` bean
- How to define **mixed authorization rules**:
  - some endpoints require authentication
  - some endpoints are public (`permitAll`)
- Enabling both **form login** and **HTTP Basic** (with defaults)
- Using Spring Boot’s **default user** (`spring.security.user.*`) as the authentication source
- How Spring Security behaves when you define only authorization + login mechanism, but **no custom users** (`UserDetailsService`) and **no custom auth provider**

In other words:

- App 01 relies entirely on defaults.
- App 02 keeps the default user, but starts taking control of *authorization rules* and *login mechanisms*.

## Module location

- `Backend Projects/spring-boot-app-02-default-configuration`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
  - Spring MVC + embedded servlet container.
- `spring-boot-starter-security`
  - Spring Security core + auto-config.
- `spring-boot-starter-test` + `spring-security-test`
  - Test support.

## Configuration (`application.properties`)

File:

- `src/main/resources/application.properties`

Key settings:

- `spring.security.user.name`
  - Uses a default username (fallback: `user`) but supports overriding via env var `SPRING_SECURITY_USER_NAME`.
- `spring.security.user.password`
  - Uses a default password (fallback: `password`) but supports overriding via env var `SPRING_SECURITY_USER_PASSWORD`.
- `logging.level.org.springframework.security=TRACE`
  - Enables detailed Spring Security debug logs (controllable via `SPRING_SECURITY_LOG_LEVEL`).
- `logging.pattern.console`
  - Overrides console log pattern.

Important detail:

- The default in-memory user still exists because you did not define a custom `UserDetailsService`.
- Your explicit `SecurityFilterChain` overrides the default “secure everything” behavior.

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/org/SpringSecurityApplication.java`

Responsibility:

- Standard Spring Boot entry point (`@SpringBootApplication`).
- Component scans `com.org` and subpackages, which is why the controllers and `SecurityConfig` are picked up.

### 2) Controllers (endpoints)

These controllers are “training stubs”: they return static strings, but they represent typical protected resources.

Files:

- `src/main/java/com/org/controller/AccountController.java`
  - `GET /myAccount`
- `src/main/java/com/org/controller/BalanceController.java`
  - `GET /myBalance`
- `src/main/java/com/org/controller/LoansController.java`
  - `GET /myLoans`
- `src/main/java/com/org/controller/CardsController.java`
  - `GET /myCards`
- `src/main/java/com/org/controller/NoticesController.java`
  - `GET /notices`
- `src/main/java/com/org/controller/ContactController.java`
  - `GET /contact`

Conceptually, these map to two security categories:

- **Authenticated endpoints** (should return `401` if you aren’t logged in)
  - `/myAccount`, `/myBalance`, `/myLoans`, `/myCards`
- **Public endpoints** (available without authentication)
  - `/notices`, `/contact` (and `/error`)

## Spring Security configuration

### Where the security rules live

File:

- `src/main/java/com/org/config/SecurityConfig.java`

This class defines:

- A `@Configuration` class that participates in component scanning.
- A `@Bean` method that returns `SecurityFilterChain`.

This is the central idea of modern Spring Security (5.7+ style):

- You configure `HttpSecurity`.
- You build it to produce a `SecurityFilterChain`.
- Spring Security uses that filter chain to secure incoming requests.

### The `SecurityFilterChain` bean (authoritative behavior)

Method:

- `defaultSecurityFilterChain(HttpSecurity http)`

Key configuration blocks:

#### 1) Authorization rules (`authorizeHttpRequests`)

The module uses:

- `requestMatchers("/myAccount", "/myBalance", "/myLoans", "myCards").authenticated()`
- `requestMatchers("/notices", "/contact", "/error").permitAll()`

Meaning:

- If the request path matches the first list, Spring Security requires a valid authenticated `Authentication` in the `SecurityContext`.
- If the request path matches the second list, the request is allowed through without authentication.

Important nuance:

- Notice the matcher uses `"myCards"` (missing the leading `/`). In many setups this will **not match** the actual endpoint `/myCards`.
  - If it does not match, `/myCards` may fall back to default behavior (which is often “authenticated” but depends on other rules).
  - The logs at `TRACE` level will show which matcher applied.

Also note:

- This configuration does not explicitly say what happens for “all other endpoints”.
  - In typical Spring Security DSL usage, you often end with `.anyRequest().authenticated()`.
  - Here, only the listed matchers are configured; behavior for other URLs can be inferred by observing the running app + logs.

#### 2) Login mechanisms

- `http.formLogin(Customizer.withDefaults())`
  - Enables the built-in form login flow.
  - For a browser client, unauthenticated access to a protected endpoint typically results in a redirect to `/login`.
- `http.httpBasic(Customizer.withDefaults())`
  - Enables HTTP Basic authentication.
  - For API clients (curl/Postman), sending `Authorization: Basic ...` will authenticate.

Because **both** mechanisms are enabled:

- Browser UX: use form login (session-based authentication).
- Programmatic clients: use HTTP Basic.

#### 3) CSRF

- CSRF is not explicitly disabled in this module.
- Because the sample endpoints are GET-only, CSRF typically won’t block them.
- If you add POST/PUT/DELETE endpoints later, you may need to deal with CSRF tokens (especially with form login).

### Authentication source

This module does not define any of:

- `UserDetailsService`
- `PasswordEncoder`
- `AuthenticationProvider`

So Spring Boot falls back to:

- An auto-configured in-memory user whose credentials come from:
  - `spring.security.user.name`
  - `spring.security.user.password`

## Filter chain behavior (conceptual)

With form login + HTTP Basic enabled, and an authorization policy, the filter chain will include (conceptually):

- Filters that establish/restore the `SecurityContext`
- Filters that process authentication:
  - `UsernamePasswordAuthenticationFilter` (form login)
  - `BasicAuthenticationFilter` (HTTP Basic)
- Filters that enforce authorization:
  - `AuthorizationFilter`
- Filters that translate security exceptions to responses:
  - `ExceptionTranslationFilter`

The exact list/order is best learned by reading the `TRACE` logs when hitting an endpoint.

## End-to-end request flows

### Flow A: calling a public endpoint (`GET /notices`)

1. Request hits Spring Security filter chain.
2. Authorization rules evaluate matchers.
3. `/notices` matches the `permitAll` rule.
4. Request reaches `NoticesController#getNotices()`.
5. Response is returned (`200 OK`).

### Flow B: calling a protected endpoint without credentials (`GET /myAccount`)

1. Request hits Spring Security filter chain.
2. Authorization rules see `/myAccount` requires authentication.
3. No authentication is present.
4. Spring Security begins an authentication entry flow:
   - For non-browser clients, this typically becomes `401 Unauthorized` (HTTP Basic challenge).
   - For browsers, it may redirect to the form login page.

### Flow C: calling a protected endpoint with HTTP Basic (`GET /myAccount`)

1. Client sends `Authorization: Basic base64(user:password)`.
2. `BasicAuthenticationFilter` extracts credentials.
3. AuthenticationManager authenticates using the in-memory user.
4. `SecurityContext` is populated.
5. Authorization passes.
6. Controller executes and returns `200 OK`.

## How to run / verify

Run the Spring Boot app (IDE run or Maven).

Suggested checks:

- `GET /notices` without credentials
  - Expect: `200 OK`
- `GET /contact` without credentials
  - Expect: `200 OK`
- `GET /myAccount` without credentials
  - Expect: `401` (API client) or redirect to login (browser)
- `GET /myAccount` with HTTP Basic using:
  - username: `spring.security.user.name`
  - password: `spring.security.user.password`
  - Expect: `200 OK`

## What to look for in logs

Because `logging.level.org.springframework.security=TRACE`, you can learn:

- Which `requestMatcher` rule matched each request
- Which authentication mechanism activated (Basic vs form login)
- Whether the `SecurityContext` was populated
- Why an unauthenticated request was rejected or redirected
