# Backend App 04 — Manage User (Database) (`spring-boot-app-04-manage-user-database`)

## What this application demonstrates

This module is the first one that moves from “in-memory users” to **database-backed users**.

It demonstrates:

- Storing users in a database (MySQL) via a JPA entity (`Customer`)
- Authenticating using a custom `UserDetailsService` (`CustomUserDetailsService`) that loads user records from the database
- A public registration endpoint (`POST /register`) that:
  - receives a JSON payload
  - encodes the password
  - persists the user
- A custom `SecurityFilterChain` that:
  - **disables CSRF** (to make POST registration simple for API clients)
  - protects account/balance/loans/cards endpoints
  - permits notices/contact/error/register
- A `PasswordEncoder` bean using Spring’s delegating encoder
- An optional `CompromisedPasswordChecker` bean that demonstrates integration with HaveIBeenPwned

This module is a key “real world” step:

- In App 03, users are hard-coded in the app.
- In App 04, users are data-driven and can be created at runtime.

## Module location

- `Backend Projects/spring-boot-app-04-manage-user-database`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
  - REST controllers.
- `spring-boot-starter-security`
  - Spring Security.
- `spring-boot-starter-data-jpa`
  - JPA/Hibernate + repository abstraction.
- `spring-boot-starter-jdbc`
  - JDBC support (also relevant if you choose to use `JdbcUserDetailsManager`).
- `mysql-connector-j` (runtime)
  - MySQL driver.

Notable configuration detail:

- `<java.version>` is set to `17`, but the Maven compiler plugin is configured with `<source>21</source>` and `<target>21</target>`.

## Configuration (`application.properties`)

File:

- `src/main/resources/application.properties`

Key settings:

- `spring.datasource.url=jdbc:mysql://${DATABASE_HOST:localhost}:${DATABASE_PORT:3306}/${DATABASE_NAME:springsecurity}`
- `spring.datasource.username=${DATABASE_USERNAME:root}`
- `spring.datasource.password=${DATABASE_PASSWORD:ashish123}`
- `spring.jpa.show-sql` and `hibernate.format_sql`
  - Enable readable SQL logs.
- `logging.level.org.springframework.security=TRACE`
  - Very helpful for understanding authn/authz decisions.

Important implications:

- This module expects a running MySQL instance.
- Credentials and DB name can be overridden via environment variables.

## Database initialization / schema expectations

### Provided script

File:

- `src/main/resources/sql/scripts.sql`

This file contains:

- Example Spring Security JDBC tables (`users`, `authorities`) and sample inserts
- A separate application-specific table for this module: `customer`

Important nuance:

- The script contains some inconsistent lines (e.g. `insert into authoroities ...` typo and `'{bcrypt}{bcrypt}...'` double prefix). Treat it as a training reference rather than production-grade migration.

### The `customer` table

The `customer` table is the one actively used by this module’s JPA entity:

- columns:
  - `id` (auto-increment)
  - `email`
  - `pwd`
  - `role`

The script also inserts two initial customers:

- `user@test.com` with `{noop}userwelove@12345` and role `read`
- `admin@test.com` with a bcrypt hash and role `admin`

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/org/SpringSecurityApplication.java`

Responsibility:

- Standard Spring Boot entrypoint.
- Scans `com.org` and subpackages.

### 2) Domain model (JPA)

File:

- `src/main/java/com/org/model/Customer.java`

Role:

- Represents the authenticated principal as persisted data.
- Fields:
  - `email` -> used as the username for login
  - `pwd` -> stored encoded password
  - `role` -> stored as a single authority string

Mapping:

- `@Entity`
- `@Table(name = "customer")`

### 3) Repository

File:

- `src/main/java/com/org/repository/CustomerRepository.java`

Key method:

- `Optional<Customer> findByEmail(String email)`

Why this method matters:

- Spring Security needs a way to load a user record by “username”.
- In this module, “username” is actually the `email`.

### 4) Custom `UserDetailsService`

File:

- `src/main/java/com/org/config/CustomUserDetailsService.java`

Responsibility:

- Implements `UserDetailsService`.
- Adapts your `Customer` entity into Spring Security’s `UserDetails`:
  - username = `customer.getEmail()`
  - password = `customer.getPwd()`
  - authorities = `List.of(new SimpleGrantedAuthority(customer.getRole()))`

Control flow:

- When a user attempts to authenticate (form login or HTTP Basic), Spring Security calls:
  - `loadUserByUsername(username)`
- This module loads from the database via `CustomerRepository#findByEmail`.

### 5) Controllers (endpoints)

Protected resource-style endpoints:

- `GET /myAccount` (`AccountController`)
- `GET /myBalance` (`BalanceController`)
- `GET /myLoans` (`LoansController`)
- `GET /myCards` (`CardsController`)

Public endpoints:

- `GET /notices` (`NoticesController`)
- `GET /contact` (`ContactController`)

Registration endpoint:

- `POST /register` (`UserController`)

#### `/register` flow

`UserController#registerUser(Customer customer)`:

- Accepts a JSON payload mapped to `Customer`.
- Encodes the incoming password using `PasswordEncoder`:
  - `passwordEncoder.encode(customer.getPwd())`
- Persists the entity via `customerRepository.save(customer)`
- Returns:
  - `201 CREATED` on success
  - `400 BAD_REQUEST` if save didn’t result in an ID
  - `500 INTERNAL_SERVER_ERROR` for exceptions

## Spring Security configuration

### Where the security rules live

File:

- `src/main/java/com/org/config/SecurityConfig.java`

### `SecurityFilterChain` behavior

Key configuration:

- `http.csrf(AbstractHttpConfigurer::disable)`
  - This is primarily here to make `/register` usable without CSRF tokens.

Authorization rules:

- Authenticated:
  - `/myAccount`, `/myBalance`, `/myLoans`, `myCards`
- Public:
  - `/notices`, `/contact`, `/error`, `/register`

Nuance:

- As in previous modules, the matcher uses `"myCards"` without a leading `/`. Confirm actual behavior for `/myCards` via `TRACE` logs.

Login mechanisms:

- `formLogin(Customizer.withDefaults())`
- `httpBasic(Customizer.withDefaults())`

Meaning:

- Browser-based users can login via the default Spring Security form login page.
- API clients can authenticate via HTTP Basic.

### Authentication source

This module does not declare an explicit `@Bean UserDetailsService`, but it has a `@Service` implementation of `UserDetailsService` (`CustomUserDetailsService`).

Outcome:

- Spring Security will use `CustomUserDetailsService` as the user lookup source.
- User credentials + role come from the `customer` table.

### Alternative demonstrated (commented out)

`SecurityConfig` includes a commented option:

- `JdbcUserDetailsManager(DataSource dataSource)`

That alternative corresponds to the `users`/`authorities` tables from Spring Security’s default JDBC schema.

This module is effectively showing two DB-backed approaches:

- **JPA + custom `UserDetailsService`** (what is active)
- **JdbcUserDetailsManager** (reference/optional)

### Password encoding

Bean:

- `PasswordEncoder passwordEncoder()` -> `PasswordEncoderFactories.createDelegatingPasswordEncoder()`

This is critical because:

- `/register` stores encoded passwords.
- Login must verify encoded passwords.

### Compromised password checker

Bean:

- `CompromisedPasswordChecker compromisedPasswordChecker()` -> `HaveIBeenPwnedRestApiPasswordChecker`

This is an example of adding password hygiene infrastructure.

As with earlier modules:

- The presence of this bean does not automatically reject passwords everywhere; it becomes meaningful when integrated into password creation/reset rules.

## End-to-end request flows

### Flow A: public endpoint (`GET /notices`)

1. Request enters the Spring Security filter chain.
2. Matches `permitAll`.
3. Controller returns `200 OK`.

### Flow B: register a new user (`POST /register`)

1. Request enters filter chain.
2. `/register` is `permitAll`.
3. `UserController` encodes the password.
4. User is saved to the database.
5. Response is `201 CREATED`.

Because CSRF is disabled:

- You can call `/register` from curl/Postman without CSRF tokens.

### Flow C: authenticate with HTTP Basic (`GET /myAccount`)

1. Client sends `Authorization: Basic ...`.
2. Spring Security extracts credentials.
3. AuthenticationManager calls `CustomUserDetailsService#loadUserByUsername(email)`.
4. Repository loads the `Customer` by email.
5. Password is verified using the delegating `PasswordEncoder`.
6. Authority is created from `customer.role`.
7. Authorization passes; controller runs.

## How to run / verify

Prerequisite:

- A MySQL database available at the configured host/port.
- Database schema contains the `customer` table.

Useful checks:

- `GET /notices` without credentials
  - Expect: `200 OK`
- `POST /register` with JSON:
  - Expect: `201 CREATED`
- `GET /myAccount` without credentials
  - Expect: redirect (browser) or `401` (API client)
- `GET /myAccount` with Basic auth using an existing DB user (e.g. `user@test.com`)
  - Expect: `200 OK`

## What to look for in logs

With `org.springframework.security=TRACE`, verify:

- Requests to `/register` are permitted without authentication
- Requests to protected endpoints cause user lookup through `CustomUserDetailsService`
- Password verification uses the correct encoder
- Authority is loaded from the `role` column
