# Backend App 01 — Getting Started (`spring-boot-app-01-getting-started`)

## What this application demonstrates

This is the smallest possible Spring Boot + Spring Security application in the repository.

It demonstrates:

- Spring Security **auto-configuration** with no custom `SecurityConfig`
- The **default user** and password configured via `application.properties`
- A single REST endpoint (`/welcome`) protected by default authentication

## Module location

- `Backend Projects/spring-boot-app-01-getting-started`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
  - Provides Spring MVC and embedded Tomcat.
- `spring-boot-starter-security`
  - Enables Spring Security and its default filter chain.
- `spring-boot-starter-test` + `spring-security-test`
  - Test support.

## Configuration (`application.properties`)

File:

- `src/main/resources/application.properties`

Key settings:

- `spring.security.user.name`
  - Sets the in-memory default username.
- `spring.security.user.password`
  - Sets the in-memory default password.
- `logging.level.org.springframework.security=TRACE`
  - Turns on very verbose Spring Security logs to help you see how the filter chain behaves.

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/org/springsecuritysect1/Springsecuritysect1Application.java`

Responsibility:

- Standard Spring Boot entry point (`@SpringBootApplication`).
- Enables component scanning within `com.org.springsecuritysect1`.

### 2) Controller

File:

- `src/main/java/com/org/springsecuritysect1/WelcomeController.java`

Endpoint:

- `GET /welcome`

Behavior:

- Returns a static string: `"Welcome to Spring Security Application"`.

## Spring Security behavior in this app (auto-config)

Because there is **no custom** `SecurityFilterChain` bean:

- Spring Boot applies default Spring Security configuration.
- By default, most endpoints require authentication.

### Authentication mechanism (default)

With `spring-boot-starter-security` on the classpath and no override:

- Spring Security creates a default in-memory user.
- In this project, the username/password are explicitly set in `application.properties`.

### Authorization mechanism (default)

- Requests to `/welcome` are authenticated by default.
- If you call `/welcome` without credentials, you should receive `401 Unauthorized`.

### Filter chain (conceptual)

At runtime, you will see a default filter chain in logs (TRACE enabled).

Conceptually it includes filters such as:

- `SecurityContextHolderFilter`
- `UsernamePasswordAuthenticationFilter` (form login support)
- `BasicAuthenticationFilter` (HTTP Basic support)
- `ExceptionTranslationFilter`
- `AuthorizationFilter`

Exact filter ordering can vary slightly by Spring Security version, but the important idea is:

- Filters run before your controller.
- They enforce authentication/authorization.

## End-to-end request flow

### `GET /welcome`

1. Request arrives at the application.
2. Spring Security filter chain runs.
3. If credentials are missing/invalid:
   - Spring Security returns `401`.
4. If credentials are valid:
   - Request reaches `WelcomeController#welcome()`.
5. Controller returns the welcome message.

## How to run / verify

From this module directory, run the Spring Boot app (e.g. via IDE or Maven).

Then test:

- Call `GET /welcome` **without** credentials
  - Expect: `401 Unauthorized`
- Call `GET /welcome` **with** HTTP Basic credentials
  - Username: from `spring.security.user.name`
  - Password: from `spring.security.user.password`
  - Expect: `200 OK` with the welcome message

## What to look for in logs

Because the module sets `logging.level.org.springframework.security=TRACE`, you can observe:

- Which filters run for `/welcome`
- Why a request was accepted or rejected
- How authentication is established in the `SecurityContext`
