# Backend App 06 — Authentication Provider (`spring-boot-app-06-authentication-provider`)

## What this application demonstrates

This module demonstrates a key Spring Security extensibility point:

- Implementing a **custom `AuthenticationProvider`** to control username/password authentication.

Compared to the previous module (DB-backed users):

- App 04 showed how to load a user from the database using `UserDetailsService`.
- App 06 still uses `UserDetailsService` (DB-backed), but adds a custom `AuthenticationProvider` that:
  - pulls username/password from the authentication request
  - loads user details via `UserDetailsService`
  - verifies passwords via `PasswordEncoder`
  - returns an authenticated `Authentication` (or throws)

It also demonstrates profile-based wiring:

- **Non-production** configuration and provider are active when `prod` is NOT enabled.
- **Production** configuration and provider are active when `prod` is enabled.

## Module location

- `Backend Projects/spring-boot-app-06-authentication-provider`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
  - REST endpoints.
- `spring-boot-starter-security`
  - Spring Security.
- `spring-boot-starter-data-jpa`
  - JPA entities + repository.
- `spring-boot-starter-jdbc`
  - JDBC support (not the primary approach here, but present).
- `mysql-connector-j` (runtime)
  - MySQL driver.

As in App 04, note:

- `<java.version>` is `17`, while the compiler plugin uses source/target `21`.

## Configuration (`application.properties` and `application_prod.properties`)

### `application.properties`

Key settings:

- `spring.config.import=application_prod.properties`
  - Always loads the prod property file as an additional property source.
- `spring.profiles.active=default`
  - The active profile is `default` unless overridden.
- `spring.datasource.*`
  - MySQL connection details (host/port/name/username/password).
- `logging.level.org.springframework.security=TRACE`
  - Very verbose logs to observe authentication provider behavior.

### `application_prod.properties`

Key settings:

- `spring.config.activate.on-profile=prod`
  - These properties only take effect when `prod` profile is active.
- `logging.level.org.springframework.security=ERROR`
  - Reduces noise in prod.

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/org/SpringSecurityApplication.java`

Responsibility:

- Standard Spring Boot entry point.

### 2) Domain model + repository (database-backed users)

This module continues using the same basic DB-backed user concept:

- JPA entity: `com.org.model.Customer`
  - fields: `email`, `pwd`, `role`
  - maps to table: `customer`
- Repository: `com.org.repository.CustomerRepository`
  - `Optional<Customer> findByEmail(String email)`

### 3) `UserDetailsService` (user lookup)

File:

- `src/main/java/com/org/config/CustomUserDetailsService.java`

Role:

- Implements `UserDetailsService`.
- Loads `Customer` by email.
- Converts it into Spring Security `UserDetails`:
  - username = `email`
  - password = `pwd`
  - authorities = `role` (as a `SimpleGrantedAuthority`)

This service is used by the custom authentication provider.

### 4) Custom `AuthenticationProvider` (core of this module)

In Spring Security, username/password authentication is typically handled by a DAO-based provider.

This module demonstrates how to implement your own provider by implementing:

- `org.springframework.security.authentication.AuthenticationProvider`

#### Non-prod provider

File:

- `src/main/java/com/org/config/CustomUsernamePwdAuthenticationProvider.java`

Annotations:

- `@Component`
- `@Profile("!prod")`

Logic (`authenticate` method):

1. Read username from `authentication.getName()`.
2. Read raw password from `authentication.getCredentials()`.
3. Load user record through `userDetailsService.loadUserByUsername(username)`.
4. Verify password with `passwordEncoder.matches(raw, stored)`.
5. If valid:
   - return `new UsernamePasswordAuthenticationToken(username, pwd, userDetails.getAuthorities())`
6. If invalid:
   - throw `BadCredentialsException("Invalid password")`

Important nuance:

- The returned token uses the raw password (`pwd`) as credentials. In many production implementations, you would typically avoid keeping raw credentials after authentication and/or return an authentication with `null` credentials.

The code contains a placeholder comment:

- “Fetch Age Details and perform validation to check age > 18”

This indicates the intent of custom providers:

- You can add domain-specific checks during authentication (tenant checks, account status checks, device checks, risk signals, etc.).

#### Prod provider

File:

- `src/main/java/com/org/config/prod/CustomUsernamePwdAuthenticationProviderProd.java`

Annotations:

- `@Component`
- `@Profile("prod")`

Logic:

- Functionally the same as non-prod, but separated so you can evolve production checks independently.

### 5) Security configuration (`SecurityFilterChain`) with profiles

This module includes two `SecurityConfig` classes.

#### Non-prod security config

File:

- `src/main/java/com/org/config/SecurityConfig.java`

Annotations:

- `@Profile("!prod")`
- `@Configuration`

Defines beans:

- `SecurityFilterChain`
- `PasswordEncoder` (delegating)
- `CompromisedPasswordChecker`

#### Prod security config

File:

- `src/main/java/com/org/config/prod/SecurityConfigProd.java`

Annotations:

- `@Profile("prod")`
- `@Configuration`

Defines the same bean set as non-prod.

#### Authorization rules

Both configs use the same endpoint rules:

- Authenticated:
  - `/myAccount`, `/myBalance`, `/myLoans`, `myCards`
- Public:
  - `/notices`, `/contact`, `/error`, `/register`

Nuance:

- `"myCards"` is missing the leading `/`.
- Confirm behavior for `/myCards` using `TRACE` logs.

#### CSRF

- CSRF is disabled:
  - `http.csrf(AbstractHttpConfigurer::disable)`

This makes `POST /register` usable without CSRF tokens.

#### Login mechanisms

- Form login: `http.formLogin(Customizer.withDefaults())`
- HTTP Basic: `http.httpBasic(Customizer.withDefaults())`

### 6) Controllers (endpoints)

Resource endpoints:

- `GET /myAccount`
- `GET /myBalance`
- `GET /myLoans`
- `GET /myCards`

Public endpoints:

- `GET /notices`
- `GET /contact`

Registration:

- `POST /register` (`UserController`)
  - Encodes password with `PasswordEncoder` and stores the new `Customer`.

## How the custom AuthenticationProvider fits into the login flow

### What triggers the provider

When you authenticate via:

- Form login (submitting username/password)
- HTTP Basic (`Authorization: Basic ...`)

Spring Security constructs an `Authentication` request token (commonly `UsernamePasswordAuthenticationToken`) and asks the configured `AuthenticationManager` to authenticate it.

During that process:

- The manager iterates over available `AuthenticationProvider`s.
- It calls `supports(...)` to see which provider can handle the token type.
- Your custom provider returns `true` for `UsernamePasswordAuthenticationToken`.

### Control flow

1. Request hits filter chain.
2. Basic or form login filter extracts username/password.
3. An unauthenticated `UsernamePasswordAuthenticationToken` is created.
4. `AuthenticationManager` delegates to your `CustomUsernamePwdAuthenticationProvider(Prod)`.
5. Provider loads user via `CustomUserDetailsService` (DB lookup).
6. Provider verifies password via `PasswordEncoder.matches`.
7. If valid, provider returns an authenticated token.
8. Security context is populated.
9. Authorization rules are applied.

## How to run / verify

Prerequisites:

- MySQL available with a `customer` table containing users (or register new users).

Suggested checks:

- `GET /notices` without auth
  - Expect: `200 OK`
- `POST /register` without auth
  - Expect: `201 CREATED`
- `GET /myAccount` without auth
  - Expect: redirect (browser) or `401` (API client)
- `GET /myAccount` with HTTP Basic using a DB user
  - Expect: `200 OK`

To test profile switching:

- Default (non-prod): profile is `default` -> non-prod config/provider active.
- Production: enable `prod` profile -> prod config/provider active.

## What to look for in logs

Non-prod uses `TRACE`:

- You can observe:
  - which provider is used
  - whether password matches succeeded
  - which matchers were applied

Prod uses `ERROR` for Spring Security logs:

- Behavior is the same, but less verbose.
