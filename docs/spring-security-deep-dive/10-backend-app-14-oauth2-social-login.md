# Backend App 14 — OAuth2 Social Login (`spring-boot-app-14-oauth2-social-login`)

## What this application demonstrates

This module demonstrates **OAuth2 Login (social login)** using Spring Security’s OAuth2 Client support.

It demonstrates:

- Enabling `oauth2Login()` alongside traditional `formLogin()`
- Creating an in-memory `ClientRegistrationRepository` programmatically (instead of using `spring.security.oauth2.client.registration.*` properties)
- Using Spring Security’s built-in provider template:
  - `CommonOAuth2Provider.GITHUB`
- Protecting a single MVC endpoint (`/secure`) and permitting everything else
- Observing the difference between authentication types at runtime:
  - `UsernamePasswordAuthenticationToken` (form login)
  - `OAuth2AuthenticationToken` (OAuth2 login)

## Module location

- `Backend Projects/spring-boot-app-14-oauth2-social-login`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-security`
  - Core Spring Security.
- `spring-boot-starter-oauth2-client`
  - Enables OAuth2 login and client features.
- `spring-boot-starter-oauth2-resource-server`
  - Present, but the module’s `SecurityConfig` primarily demonstrates OAuth2 login (client-side). A resource server configuration is not explicitly shown in the code we inspected.
- `spring-boot-starter-web`
  - Spring MVC.

## Configuration (`application.properties`)

File:

- `src/main/resources/application.properties`

Highlights:

- `logging.level.org.springframework.security=TRACE`
  - Lets you observe the OAuth2 login filter chain and redirects.
- Default username/password properties are present:
  - `spring.security.user.name=user`
  - `spring.security.user.password=password`

OAuth2 client registration properties are included but **commented out**.

Important nuance:

- This module configures the OAuth client registration in Java (`ClientRegistrationRepository` bean), so the property-based configuration is intentionally not used.

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/myorg/Springsect14oauth2Application.java`

Responsibility:

- Standard Spring Boot entry point.

### 2) Security configuration

File:

- `src/main/java/com/myorg/config/SecurityConfig.java`

This class defines two key beans:

- `SecurityFilterChain`
- `ClientRegistrationRepository`

#### `SecurityFilterChain`

Configuration:

- Authorization:
  - `/secure` -> `authenticated()`
  - everything else -> `permitAll()`
- Authentication mechanisms:
  - `formLogin(Customizer.withDefaults())`
  - `oauth2Login(Customizer.withDefaults())`

What this means:

- If you navigate to `/secure` in a browser:
  - you’ll be prompted to authenticate
  - you can authenticate either via:
    - form login (default user `user/password`)
    - OAuth2 login (GitHub)

#### `ClientRegistrationRepository`

Bean:

- `ClientRegistrationRepository clientRegistrationRepository()`

Implementation:

- Builds a GitHub client registration using:
  - `CommonOAuth2Provider.GITHUB.getBuilder("github")`
- Stores it in an `InMemoryClientRegistrationRepository`.

Key concept:

- Spring Security uses the `ClientRegistrationRepository` to know:
  - which OAuth providers exist
  - client id/secret
  - authorization/token endpoints
  - scopes

Security note (implementation detail):

- The `clientId` and `clientSecret` are hard-coded in `SecurityConfig`. In a real setup you would typically supply these via environment variables or a secrets manager.

### 3) Controller

File:

- `src/main/java/com/myorg/controller/SecureController.java`

Endpoint:

- `GET /secure`

Behavior:

- Accepts `Authentication` as a method parameter.
- Checks the runtime type:
  - `UsernamePasswordAuthenticationToken` -> indicates form login
  - `OAuth2AuthenticationToken` -> indicates OAuth2 login
- Returns a view name: `secure.html`

Important nuance:

- The module’s `templates/` directory appears empty, so `secure.html` may not exist yet.
  - The important learning point is still the security behavior and how Spring populates the `Authentication`.

## End-to-end request flows

### Flow A: access `/secure` without being logged in

1. Browser calls `GET /secure`.
2. Authorization rule requires authentication.
3. Spring Security begins an authentication flow.
4. Because both `formLogin` and `oauth2Login` are enabled, the login experience may present options depending on Spring defaults and available client registrations.

### Flow B: login with username/password

1. User authenticates using Spring Security’s default form login.
2. Authentication becomes a `UsernamePasswordAuthenticationToken`.
3. Request reaches `SecureController#securePage(...)`.

### Flow C: login with OAuth2 (GitHub)

1. User chooses OAuth2 login.
2. Spring redirects to GitHub authorization endpoint.
3. User authorizes the app.
4. GitHub redirects back to the application.
5. Spring Security exchanges the authorization code for tokens.
6. Authentication becomes an `OAuth2AuthenticationToken`.
7. Request reaches `SecureController#securePage(...)`.

## How to run / verify

1. Start the application.
2. Navigate to `http://localhost:8080/secure`.
3. Verify both authentication methods:

- Form login:
  - username: `user`
  - password: `password`

- OAuth2 login:
  - Ensure the configured GitHub OAuth App settings (client id/secret + redirect URI) match what Spring Security expects.

## What to look for in logs

With `org.springframework.security=TRACE`, you can observe:

- Redirects to the OAuth2 authorization endpoint
- The callback handling and token exchange
- The creation of `OAuth2AuthenticationToken`
- Authorization decisions for `/secure`
