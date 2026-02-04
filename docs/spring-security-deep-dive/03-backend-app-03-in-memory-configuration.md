# Backend App 03 — In-Memory Configuration (`spring-boot-app-03-in-memory-configuration`)

## What this application demonstrates

This module builds directly on App 02 (default configuration), but changes one core thing:

- Instead of using Spring Boot’s `spring.security.user.*` default user, it defines an explicit **in-memory user store** using `InMemoryUserDetailsManager`.

It demonstrates:

- Creating a custom `UserDetailsService` bean backed by **in-memory users**
- How Spring Security chooses an authentication source when a `UserDetailsService` bean is present
- Using mixed password formats with a **delegating password encoder** (via `PasswordEncoderFactories`)
- (Conceptually) how “compromised password” checks can be plugged into your application via `CompromisedPasswordChecker`
- The same general URL authorization approach as the previous module (authenticated vs public endpoints)

## Module location

- `Backend Projects/spring-boot-app-03-in-memory-configuration`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
  - Spring MVC.
- `spring-boot-starter-security`
  - Spring Security.
- `spring-boot-devtools`
  - Developer-time reload helpers.
- `lombok`
  - Present as a dependency (note: this module imports `lombok.experimental.WithBy` in `SecurityConfig`, but that import is not functionally used by the security setup).

## Configuration (`application.properties`)

File:

- `src/main/resources/application.properties`

Key settings:

- `spring.application.name`
- The `spring.security.user.name` and `spring.security.user.password` properties are **commented out**.
  - That is intentional: this app wants you to use the in-memory `UserDetailsService` from `SecurityConfig` instead of the default user.
- `logging.level.org.springframework.security=TRACE`
  - Useful to see which authentication provider is used and how requests are authorized.

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/org/SpringSecurityApplication.java`

Responsibility:

- Standard Spring Boot entry point.
- Scans `com.org` and subpackages.

### 2) Controllers (endpoints)

These controllers mirror the previous modules and return static strings.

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

As in App 02:

- **Authenticated endpoints** (intended):
  - `/myAccount`, `/myBalance`, `/myLoans`, `/myCards`
- **Public endpoints**:
  - `/notices`, `/contact` (and `/error`)

## Spring Security configuration

### Where the security rules live

File:

- `src/main/java/com/org/config/SecurityConfig.java`

This is the authoritative security configuration. It defines multiple beans:

- `SecurityFilterChain`
- `UserDetailsService`
- `PasswordEncoder`
- `CompromisedPasswordChecker`

### 1) `SecurityFilterChain` (`defaultSecurityFilterChain`)

This method defines the HTTP security rules.

#### Authorization rules

The module configures:

- `.requestMatchers("/myAccount", "/myBalance", "/myLoans", "myCards").authenticated()`
- `.requestMatchers("/notices", "/contact", "/error").permitAll()`

Meaning:

- Requests matching the first list must be authenticated.
- Requests matching the second list are public.

Nuance:

- The matcher uses `"myCards"` without a leading `/`. Depending on Spring Security matcher behavior/version, this may not match `/myCards`. Use the `TRACE` logs to confirm what rule is applied for `/myCards`.

#### Login mechanisms

- `http.formLogin(Customizer.withDefaults())`
- `http.httpBasic(Customizer.withDefaults())`

So:

- Browser users can authenticate via form login.
- API clients can authenticate via HTTP Basic.

### 2) In-memory users (`userDetailsService`)

Bean:

- `UserDetailsService userDetailsService()`

Implementation:

- Creates two `UserDetails` objects using the `User` builder.
- Registers them in an `InMemoryUserDetailsManager`.

Users defined:

- `user`
  - password: `{noop}userwelove@12345`
  - authority: `read`
- `admin`
  - password: `{bcrypt}$2a$12$...` (bcrypt hash)
  - authority: `admin`

Why this matters:

- `{noop}` means “no encoding”; the password is stored as plain text.
- `{bcrypt}` indicates the stored password is a bcrypt hash.
- Spring’s delegating encoder uses the prefix to decide how to verify the password.

Practical outcome:

- You can authenticate as `user` with password `userwelove@12345`.
- You can authenticate as `admin` with password `userwelove@12345` (the comment indicates the bcrypt hash corresponds to that value).

### 3) Password encoding (`passwordEncoder`)

Bean:

- `PasswordEncoder passwordEncoder()`

Implementation:

- `PasswordEncoderFactories.createDelegatingPasswordEncoder()`

What it does:

- Provides a `DelegatingPasswordEncoder` that supports multiple password encodings.
- It can verify passwords with prefixes like `{bcrypt}`, `{noop}`, `{pbkdf2}`, etc.

Relationship to the in-memory users:

- This bean makes the “mixed password format” approach viable.
- Even if you didn’t define this bean explicitly, Spring Security would often still configure a delegating encoder in many typical setups; but defining it here makes the behavior explicit and teachable.

### 4) Compromised password checker (`compromisedPasswordChecker`)

Bean:

- `CompromisedPasswordChecker compromisedPasswordChecker()`

Implementation:

- `new HaveIBeenPwnedRestApiPasswordChecker()`

What it’s for:

- This component can check whether a password appears in known breaches, using HaveIBeenPwned’s k-anonymity API.

Important behavior note:

- Defining this bean alone does not automatically “block login” in every flow.
- It becomes relevant when integrated into password setting/reset flows, and/or into authentication flows that consult it.
- Still, it’s an important example of how you can add security hygiene checks as standard Spring beans.

## End-to-end request flows

### Flow A: public endpoint (`GET /notices`)

1. Request enters filter chain.
2. Matches `permitAll` rule.
3. Controller runs.
4. Response `200 OK`.

### Flow B: protected endpoint without credentials (`GET /myBalance`)

1. Request enters filter chain.
2. Matches `authenticated` rule.
3. No `Authentication` is present.
4. Spring Security triggers entry point:
   - Browser: redirect to login.
   - API client: `401 Unauthorized` (Basic challenge).

### Flow C: protected endpoint with HTTP Basic (`GET /myBalance`)

1. Client sends `Authorization: Basic ...`.
2. `BasicAuthenticationFilter` extracts username/password.
3. AuthenticationManager delegates to a DAO-based provider that uses your `UserDetailsService`.
4. `InMemoryUserDetailsManager` loads the user (`user` or `admin`).
5. `PasswordEncoder` verifies the password using the `{noop}` or `{bcrypt}` prefix.
6. `SecurityContext` is established.
7. Authorization passes; controller runs.

## How to run / verify

Run the Spring Boot app, then test:

- `GET /notices` without credentials
  - Expect: `200 OK`
- `GET /myAccount` without credentials
  - Expect: redirect to login (browser) or `401` (API client)
- `GET /myAccount` with Basic auth:
  - `user` / `userwelove@12345`
  - Expect: `200 OK`
- `GET /myAccount` with Basic auth:
  - `admin` / `userwelove@12345`
  - Expect: `200 OK`

## What to look for in logs

With `org.springframework.security=TRACE`, you can see:

- That the authentication provider is using your `UserDetailsService` (in-memory) rather than any default user
- Password verification and selected encoder (based on `{noop}` vs `{bcrypt}`)
- Which authorization rule matched each endpoint
