# Backend App 09 — Authorization (`spring-boot-app-09-authorization`)

## What this application demonstrates

This module is where the repository starts demonstrating **authorization** beyond “authenticated vs public”.

It demonstrates:

- Enforcing access using **roles** (`hasRole`, `hasAnyRole`) and (optionally) **authorities** (`hasAuthority`, `hasAnyAuthority`)
- Using a DB-backed user model where a user has a set of authorities (`Customer` → `Authority` relationship)
- Handling browser-based clients by configuring:
  - **CORS** (allowing `http://localhost:4200`)
  - **CSRF protection** using a cookie-based CSRF token repository
  - a custom filter (`CsrfCookieFilter`) that forces CSRF token generation so it can be exposed to clients
- Custom `401` and `403` JSON responses:
  - `CustomBasicAuthenticationEntryPoint`
  - `CustomAccessDeniedHandler`
- Session/security-context tuning:
  - `SessionCreationPolicy.ALWAYS`
  - `requireExplicitSave(false)`
- Profile split:
  - `nonprod` configuration uses role-based endpoint rules
  - `prod` configuration differs mainly in CSRF ignoring rules and simplifies authorization rules

## Module location

- `Backend Projects/spring-boot-app-09-authorization`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
- `spring-boot-starter-security`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-jdbc`
- `mysql-connector-j` (runtime)

## Configuration (`application.properties` and prod override)

### `application.properties`

Highlights:

- Active profile defaults to `default`.
- Imports `application_prod.properties`.
- MySQL datasource points to database `springsecurity2` by default.
- `server.servlet.session.timeout` defaults to `1m`.
- Security logging defaults to `TRACE`.

### `application_prod.properties`

Highlights:

- Activated only for `prod` profile.
- Security logging defaults to `ERROR`.
- Session timeout defaults to `2m`.

## Java packages & classes

### 1) Security configuration

There are two security configs, selected by profile:

- Non-prod: `com.org.config.nonprod.SecurityConfig` (`@Profile("!prod")`)
- Prod: `com.org.config.prod.SecurityConfigProd` (`@Profile("prod")`)

### 2) Controllers (endpoints)

This module follows the “banking” API pattern with REST controllers.

Protected endpoints:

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

The `/register` endpoint is used to create DB-backed users (password is encoded and `createDt` is set).

### 3) Domain model (authorization data)

#### `Customer`

File:

- `src/main/java/com/org/model/Customer.java`

Important fields:

- `email` (used as username)
- `pwd` (write-only in JSON)
- `role` (present, but in this module the endpoint rules are based on roles, while user details are built from authorities)
- `authorities` (eagerly loaded set)

Relationship:

- `@OneToMany(mappedBy = "customer", fetch = FetchType.EAGER)` to `Authority`

JSON shaping:

- Password is `@JsonProperty(WRITE_ONLY)`
- `createDt` and `authorities` are `@JsonIgnore`

#### `Authority`

File:

- `src/main/java/com/org/model/Authority.java`

Fields:

- `name` (authority string)
- `customer` (many-to-one)

### 4) Repositories

This module includes multiple Spring Data repositories for domain data.

For authorization/authentication flow, the key one is:

- `CustomerRepository#findByEmail(String email)`

### 5) Custom `UserDetailsService`

File:

- `src/main/java/com/org/config/nonprod/CustomUserDetailsService.java`

How it builds authorities:

- Loads `Customer` by email
- Converts `customer.getAuthorities()` into `List<GrantedAuthority>` using `SimpleGrantedAuthority(authority.getName())`
- Returns Spring Security `UserDetails` with those authorities

Important implication:

- The granted authorities used by Spring Security here come from the `authorities` table (via the `Authority` entity).
- The `role` field is not used to build authorities in this service.

This matters because Spring’s `hasRole("USER")` check is implemented as checking for an authority named `ROLE_USER`.

So, for role-based access rules to work cleanly, the DB authority names typically need to be:

- `ROLE_USER`, `ROLE_ADMIN`, etc.

If the DB authority names are plain `USER`/`ADMIN`, then `hasRole("USER")` will not match unless you also add the `ROLE_` prefix.

The module itself is clearly designed to teach this difference.

## Spring Security configuration deep-dive

### 1) Session and security context behavior

Both configs use:

- `securityContext(requireExplicitSave(false))`
  - SecurityContext can be saved automatically.
- `sessionCreationPolicy(SessionCreationPolicy.ALWAYS)`
  - A session is created even for anonymous interactions.

Why this matters:

- It supports browser-style clients and session-based flows.
- It makes CSRF token generation and cookie-based flows easier to observe.

### 2) CORS configuration

Configured via an inline `CorsConfigurationSource`:

- allowed origin: `http://localhost:4200`
- allowed methods: `*`
- allowed headers: `*`
- allow credentials: `true`

This configuration is typical when:

- You have a separate SPA (Angular) calling the Spring Boot backend with cookies.

### 3) CSRF configuration (cookie-based)

Non-prod:

- Enables CSRF with:
  - `CookieCsrfTokenRepository.withHttpOnlyFalse()`
  - `csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())`
- Adds filter:
  - `.addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)`

Prod:

- Same CSRF strategy, but additionally:
  - `.ignoringRequestMatchers("/contact", "/register")`

Why cookie-based CSRF is used:

- SPA frameworks often read the CSRF token from a cookie and send it back via a header.
- `withHttpOnlyFalse()` makes the cookie accessible to JavaScript (so the SPA can read it).

### 4) `CsrfCookieFilter`

File:

- `src/main/java/com/org/filter/CsrfCookieFilter.java`

Behavior:

- Reads the `CsrfToken` request attribute
- Calls `csrfToken.getToken()`

Why this is done:

- Calling `getToken()` forces token generation.
- With a cookie-based repository, this typically results in the CSRF token being written to the response cookie.

So, for browser clients:

- The first request can establish the CSRF cookie.

### 5) Authorization rules

#### Non-prod (`com.org.config.nonprod.SecurityConfig`)

This is the “teaching” configuration.

The code shows two styles:

- Authority-based rules (commented out)
- Role-based rules (active)

Active role-based rules:

- `/myAccount` -> `hasRole("USER")`
- `/myBalance` -> `hasAnyRole("USER", "ADMIN")`
- `/myLoans` -> `hasRole("USER")`
- `/myCards` -> `hasRole("USER")`
- `/user` -> `authenticated()`
- public:
  - `/notices`, `/contact`, `/error`, `/register`, `/invalidSession`

Commented authority-based rules show the alternative approach:

- `/myAccount` -> `hasAuthority("VIEWACCOUNT")`
- `/myBalance` -> `hasAnyAuthority("VIEWACCOUNT", "VIEWBALANCE")`
- etc.

This is the core lesson of the module:

- “Roles” are a convention (authority strings prefixed with `ROLE_`).
- “Authorities” are the general mechanism.

#### Prod (`com.org.config.prod.SecurityConfigProd`)

Prod config uses simpler rules:

- `/myAccount`, `/myBalance`, `/myLoans`, `myCards`, `/user` -> `authenticated()`
- public endpoints remain the same.

### 6) Authentication mechanisms and exception handling

Both configs enable:

- `formLogin(Customizer.withDefaults())`
- `httpBasic(...)` with custom entry point

Custom responses:

- `CustomBasicAuthenticationEntryPoint` produces JSON `401`.
- `CustomAccessDeniedHandler` produces JSON `403`.

## End-to-end request flows

### Flow A: SPA-friendly CSRF bootstrap

1. Browser (Angular) calls a public endpoint like `GET /notices`.
2. Spring Security runs CSRF machinery.
3. `CsrfCookieFilter` forces token creation.
4. Response includes CSRF cookie.

### Flow B: access role-protected endpoint without auth

1. Call `GET /myAccount` without credentials.
2. Authentication entry point triggers.
3. Response: `401` JSON (custom entry point).

### Flow C: access role-protected endpoint with insufficient authority

1. Authenticate successfully.
2. Call `GET /myAccount`.
3. If user does not have `ROLE_USER` (or equivalent authority required by `hasRole("USER")`), authorization fails.
4. Response: `403` JSON (custom access denied handler).

### Flow D: registration

1. `POST /register` with JSON.
2. Password is encoded and user is saved.
3. User can later authenticate via form login or HTTP Basic.

## How to run / verify

Prerequisites:

- MySQL database configured (default db name: `springsecurity2`).

Suggested checks:

- `GET /notices` without auth
  - Expect: `200 OK` and a CSRF cookie set.
- `GET /myAccount` without auth
  - Expect: `401` JSON.
- Authenticate as a user who has the correct authorities (`ROLE_USER` etc.).
- Call `/myAccount`, `/myBalance`, etc. and validate role checks.

## What to look for in logs

In non-prod (`TRACE`):

- CORS decisions
- CSRF token creation
- Which matcher rule is used (`hasRole` vs permitAll)
- Authentication entry point vs access denied handler behavior
