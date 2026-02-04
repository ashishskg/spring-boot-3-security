# FullStack App 15 — OAuth2 / OIDC with Keycloak (Backend) (`spring-boot-app-15-oauth2-keycloak`)

## What this application demonstrates

This module demonstrates securing a Spring Boot API using **Keycloak** as an OAuth2 / OpenID Connect (OIDC) provider.

It demonstrates:

- Configuring Spring Security as an **OAuth2 Resource Server**
  - validating incoming access tokens issued by Keycloak
- Two approaches to token validation (one active, one shown as an option):
  - **JWT validation** using Keycloak’s JWK Set endpoint (active)
  - **Opaque token introspection** (commented option)
- Converting Keycloak realm roles into Spring Security granted authorities:
  - mapping Keycloak `realm_access.roles` → `ROLE_<role>`
- Combining resource-server authentication with:
  - CORS configuration for Angular (`http://localhost:4200`)
  - cookie-based CSRF token strategy

## Module location

- `FullStack Projects/spring-boot-angular-04-section-15-oauth2-keycloak/backend/spring-boot-app-15-oauth2-keycloak`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-security`
- `spring-boot-starter-web`
- `spring-boot-starter-oauth2-resource-server`
  - Enables resource server support.
- `spring-boot-starter-data-jpa` + `mysql-connector-j`
  - Domain model and repository.

Note:

- `jjwt-*` dependencies are also present, but the active security configuration focuses on validating Keycloak tokens via Spring’s resource server support.

## Configuration (`application.properties`)

This module uses the same style as other fullstack backends:

- MySQL datasource (`springsecurity2` default)
- Security log level default `TRACE` (non-prod)

### Resource server configuration (Keycloak)

Key property:

- `spring.security.oauth2.resourceserver.jwt.jwk-set-uri=${JWK_SET_URI:http://localhost:8180/realms/spring-security-ashish-test/protocol/openid-connect/certs}`

What it does:

- Spring Security downloads Keycloak’s public keys from the JWK Set endpoint.
- Incoming JWT access tokens are validated by:
  - verifying signature using those keys
  - validating claims like issuer/audience depending on defaults and token content

Opaque token properties are present but commented:

- `spring.security.oauth2.resourceserver.opaque.introspection-uri`
- `spring.security.oauth2.resourceserver.opaque.introspection-client-id`
- `spring.security.oauth2.resourceserver.opaque.introspection-client-secret`

## Security configuration

### Non-prod configuration (authoritative for this demo)

File:

- `src/main/java/com/org/config/nonprod/SecurityConfig.java`

Key features:

#### 1) Stateless session policy

- `SessionCreationPolicy.STATELESS`

Meaning:

- No server-side session is used to store authentication.
- Each request must carry a bearer token.

#### 2) CORS for Angular

CORS config allows:

- `allowedOrigins: http://localhost:4200`
- `allowedMethods: *`
- `allowedHeaders: *`
- `allowCredentials: true`
- `exposedHeaders: Authorization`

Even though this module is resource-server based, exposing `Authorization` is kept consistent with other examples.

#### 3) CSRF configuration

- Uses `CookieCsrfTokenRepository.withHttpOnlyFalse()`
- Ignores CSRF for:
  - `/contact`, `/register`
- Adds `CsrfCookieFilter` after `BasicAuthenticationFilter`

In a pure bearer-token API you often disable CSRF entirely; this repo keeps a consistent “SPA-friendly CSRF cookie” pattern across multiple modules.

#### 4) Endpoint authorization rules

Configured rules:

- `/myAccount` -> `hasAnyRole("USER", "ADMIN")`
- `/myBalance` -> `hasAnyRole("USER", "ADMIN")`
- `/myLoans` -> `authenticated()`
- `/myCards` -> `hasRole("USER")`
- `/user` -> `authenticated()`
- Public:
  - `/notices`, `/contact`, `/error`, `/register`

#### 5) Resource server JWT authentication

The key line:

- `http.oauth2ResourceServer(...).jwt(jwtConfigurer -> jwtConfigurer.jwtAuthenticationConverter(jwtAuthenticationConverter))`

This enables bearer token authentication:

- Client sends `Authorization: Bearer <access_token>`
- Spring validates and parses the JWT
- Spring builds an `Authentication` from the token

### Role / authority mapping (Keycloak → Spring)

#### JWT role converter

File:

- `src/main/java/com/org/config/KeycloakRoleConverter.java`

Behavior:

- Reads claim `realm_access` from the JWT
- Extracts `roles` from it
- Converts each role into a `GrantedAuthority`:
  - `ROLE_<roleName>`

Why this is required:

- Spring Security’s `hasRole("USER")` checks for authority `ROLE_USER`.
- Keycloak emits role names without the Spring prefix.
- This converter bridges the formats.

#### Opaque token converter (optional)

File:

- `src/main/java/com/org/config/KeycloakOpaqueRoleConverter.java`

Behavior:

- Reads `preferred_username` and `realm_access.roles` from the introspection principal
- Maps roles to `ROLE_<role>`
- Returns a `UsernamePasswordAuthenticationToken` with those authorities

This is intended for the alternate “opaque token introspection” approach.

### Production configuration

File:

- `src/main/java/com/org/config/prod/SecurityConfigProd.java`

This profile configuration looks closer to earlier session-based examples:

- `SessionCreationPolicy.ALWAYS`
- `formLogin` and `httpBasic` are enabled

Important note:

- The prod profile security config shown does not include the `oauth2ResourceServer()` configuration.
- The Keycloak resource-server behavior is demonstrated primarily in the non-prod config.

## Controllers and endpoints

This module contains the usual banking endpoints.

One explicitly inspected controller:

- `UserController`
  - `GET /user` returns `Customer` for the current authenticated principal.

With Keycloak:

- The authenticated principal’s name depends on how Spring maps the JWT subject/claims.
- In many setups, it maps to `sub` unless you customize it.

## End-to-end request flows

### Flow A: call a public endpoint

1. Client calls `GET /notices`.
2. Allowed without authentication.

### Flow B: call a protected endpoint with Keycloak access token

1. Angular obtains an access token from Keycloak.
2. Angular calls backend endpoint with:
   - `Authorization: Bearer <token>`
3. Spring Security resource server:
   - fetches/uses JWK keys
   - verifies signature
   - parses claims
4. `KeycloakRoleConverter` maps Keycloak roles → Spring authorities.
5. URL authorization rules (`hasRole`, `hasAnyRole`) are evaluated.

### Flow C: missing/invalid token

- Request is rejected (typically `401`).

### Flow D: valid token but missing role

- If token does not include required realm role (e.g., `USER`), the role check fails.
- Result is `403`.

## How to run / verify

Prerequisites:

- Keycloak running (default in properties: `http://localhost:8180`).
- Realm and client configured so that:
  - tokens are issued
  - tokens include `realm_access.roles`
- Angular running on `http://localhost:4200`.

Suggested checks:

- Call `GET /notices` without token -> `200`.
- Call `GET /myAccount` with a token containing role `USER` or `ADMIN` -> `200`.
- Call `GET /myCards` with only `ADMIN` role -> should fail unless `USER` role is present.

## What to look for in logs

With `TRACE` enabled:

- Resource server JWT validation steps
- Role conversion results
- Authorization decisions for each endpoint
