# FullStack App 11 — JWT (Backend) (`spring-boot-app-11-jwt`)

## What this application demonstrates

This module is the backend part of the full-stack JWT example.

It demonstrates:

- **Stateless authentication** using a signed JWT
- Issuing a JWT after successful authentication
- Validating the JWT on subsequent requests
- How to integrate JWT with a browser SPA (Angular) via CORS:
  - exposing the `Authorization` header so the frontend can read it
- How to insert JWT filters into the Spring Security filter chain:
  - a token validator filter **before** `BasicAuthenticationFilter`
  - a token generator filter **after** `BasicAuthenticationFilter`

This is a transitional architecture between:

- session-based authentication (form login, JSESSIONID)
- fully stateless, token-based APIs

## Module location

- `FullStack Projects/spring-boot-angular-02-section-11-jwt/backend/spring-boot-app-11-jwt`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-security`
- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa` + `mysql-connector-j`
- `io.jsonwebtoken:jjwt-*` (`0.12.5`)
  - Used to build/parse/verify JWTs.

## Configuration (`application.properties`)

Highlights:

- MySQL datasource (default db: `springsecurity2`).
- `org.springframework.security=TRACE` by default (non-prod).
- Session timeout property exists, but the security configuration is **stateless** for JWT.

## Key classes and responsibilities

### 1) Security filter chain

File:

- `src/main/java/com/org/config/nonprod/SecurityConfig.java`

Highlights:

- Uses **stateless sessions**:
  - `sessionCreationPolicy(SessionCreationPolicy.STATELESS)`
- Enables CORS for Angular and exposes the `Authorization` header:
  - `allowedOrigins: http://localhost:4200`
  - `exposedHeaders: Authorization`
- CSRF is enabled (cookie repo), but certain endpoints are ignored:
  - `/contact`, `/register`, `/apiLogin`

Filter ordering (important):

- `JWTTokenValidatorFilter` runs **before** `BasicAuthenticationFilter`
- `JWTTokenGeneratorFilter` runs **after** `BasicAuthenticationFilter`

Meaning:

- Incoming requests can be authenticated via a Bearer-style JWT before Basic auth runs.
- After a successful “login-like” request, a JWT can be generated and returned.

Authorization rules:

- Protected:
  - `/myAccount` -> `hasAnyRole("USER", "ADMIN")`
  - `/myBalance` -> `hasAnyRole("USER", "ADMIN")`
  - `/myLoans` -> `hasRole("USER")`
  - `/myCards` -> `hasRole("USER")`
  - `/user` -> `authenticated()`
- Public:
  - `/notices`, `/contact`, `/error`, `/register`, `/invalidSession`, `/apiLogin`

Authentication mechanisms:

- `formLogin(withDefaults())`
- `httpBasic(...)` using a custom entry point

Even though JWT is added, Basic auth is still present and is part of how the JWT gets issued.

### 2) JWT constants

File:

- `src/main/java/com/org/util/ApplicationConstants.java`

Constants:

- `JWT_SECRET_KEY = "JWT_SECRET"`
- `JWT_SECRET_DEFAULT_VALUE = "123_jwt_secret_default_value"`
- `JWT_HEADER = "Authorization"`

Key behavior:

- The secret is read from the Spring `Environment` using `JWT_SECRET`.
- If not provided, the code falls back to the default value.

### 3) JWT generation filter

File:

- `src/main/java/com/org/filter/JWTTokenGeneratorFilter.java`

Responsibilities:

- Reads `Authentication` from `SecurityContextHolder`.
- Builds a JWT with claims:
  - `username`
  - `authorities` (comma-separated)
- Signs it with an HMAC secret (`Keys.hmacShaKeyFor(...)`).
- Writes the token into the response header:
  - `Authorization: <jwt>`

Important nuance:

- `shouldNotFilter` returns `!request.getServletPath().equals("/user")`.
  - So the generator runs **only** for `/user`.

Practical meaning:

- `/user` acts like a “token issuing” endpoint here.
  - When called with valid credentials, it returns user details and also returns a JWT in the header.

### 4) JWT validation filter

File:

- `src/main/java/com/org/filter/JWTTokenValidatorFilter.java`

Responsibilities:

- Reads the incoming header `Authorization` (as per `JWT_HEADER`).
- Parses and verifies the token signature.
- Extracts claims:
  - `username`
  - `authorities`
- Builds an `Authentication`:
  - `new UsernamePasswordAuthenticationToken(username, null, AuthorityUtils.commaSeparatedStringToAuthorityList(authorities))`
- Stores it in `SecurityContextHolder`.

Skip logic:

- `shouldNotFilter` returns `request.getServletPath().equals("/user")`.

Meaning:

- The validator runs for **all requests except** `/user`.
- This matches the idea:
  - `/user` is where a token is issued
  - everything else can be authorized based on a previously-issued token

Error handling:

- If parsing fails, it throws `BadCredentialsException("Invalid Token received!")`.

### 5) AuthenticationManager and custom provider

In `SecurityConfig` (non-prod), there is an explicit bean:

- `AuthenticationManager authenticationManager(UserDetailsService, PasswordEncoder)`

It constructs:

- a `CustomUsernamePwdAuthenticationProvider`
- a `ProviderManager` wrapping that provider
- with `eraseCredentialsAfterAuthentication(false)`

Why this matters:

- This is the backbone used for username/password authentication when issuing tokens.
- Keeping credentials can be useful for demos but is not typically recommended for production.

Provider implementations:

- `com.org.config.nonprod.CustomUsernamePwdAuthenticationProvider`
- `com.org.config.prod.CustomUsernamePwdAuthenticationProviderProd`

Both do:

- load user via `UserDetailsService`
- verify password via `PasswordEncoder.matches`
- return authenticated `UsernamePasswordAuthenticationToken`

## End-to-end flows

### Flow A: obtain a JWT

1. Client calls `GET /user` with HTTP Basic credentials.
2. Basic authentication succeeds.
3. `JWTTokenGeneratorFilter` runs (only for `/user`).
4. A JWT is created and returned in the response header `Authorization`.

### Flow B: call protected endpoints using JWT

1. Client calls `GET /myAccount` with header:
   - `Authorization: <jwt>`
2. `JWTTokenValidatorFilter` runs before `BasicAuthenticationFilter`.
3. Token is validated and `Authentication` is placed into the `SecurityContext`.
4. Authorization rules evaluate roles.
5. Controller is invoked.

### Flow C: invalid token

1. Client calls a protected endpoint with an invalid/expired token.
2. Validator throws `BadCredentialsException`.
3. Request fails (typically resulting in a `401`).

## How to run / verify

Prerequisites:

- MySQL configured with the expected schema.
- Frontend (Angular) running on `http://localhost:4200`.

Suggested steps:

- Call `GET /user` with HTTP Basic and capture `Authorization` header from the response.
- Use that token in subsequent requests to `/myAccount`, `/myBalance`, etc.
- Verify the browser can read the `Authorization` response header (CORS `exposedHeaders`).

## What to look for in logs

With `TRACE` enabled:

- Filter order:
  - validator before basic auth
  - generator after basic auth
- JWT parsing and authentication population
- Authorization decisions based on roles/authorities
