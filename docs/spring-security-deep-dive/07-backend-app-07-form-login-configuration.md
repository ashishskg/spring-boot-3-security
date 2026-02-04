# Backend App 07 — Form Login Configuration (`spring-boot-app-07-form-login-configuration`)

## What this application demonstrates

This module switches from the REST-API style of the earlier apps to a **classic Spring MVC + Thymeleaf web application**.

It demonstrates:

- Building a web UI using **Thymeleaf templates** (`src/main/resources/templates`)
- Configuring Spring Security **form login** using a **custom login page** (`/login`)
- Customizing the form login flow:
  - login page URL
  - username/password parameter names
  - default success URL
  - failure URL
- Configuring logout behavior:
  - redirect after logout
  - invalidate HTTP session
  - clear authentication
  - delete cookies (`JSESSIONID`)
- A simple secured page (`/dashboard`) that requires authentication
- Also enabling **HTTP Basic** (useful for non-browser testing)
- Demo users in an in-memory store (with both `{noop}` and `{bcrypt}` password formats)

## Module location

- `Backend Projects/spring-boot-app-07-form-login-configuration`

## Dependencies (from `pom.xml`)

Key dependencies:

- `spring-boot-starter-web`
  - Spring MVC.
- `spring-boot-starter-thymeleaf`
  - Thymeleaf template rendering.
- `spring-boot-starter-security`
  - Spring Security.
- `thymeleaf-extras-springsecurity6`
  - Makes security information usable inside Thymeleaf templates (e.g., showing UI elements based on authentication/roles).
- `spring-boot-starter-validation`
  - Bean validation support for form submissions.

## Configuration (`application.properties`)

File:

- `src/main/resources/application.properties`

This module focuses on security behavior visibility:

- `logging.level.org.springframework.security=TRACE`
- Custom console log pattern

## Templates and static assets

### Thymeleaf templates

Directory:

- `src/main/resources/templates/`

Key pages:

- `home.html` (home page)
- `login.html` (custom login page)
- `dashboard.html` (secured page)
- `contact.html` (contact form)
- `holidays.html` (dynamic holiday list)
- `courses.html`, `about.html`
- `header.html`, `footer.html` (layout fragments)

### Static assets

Directory:

- `src/main/resources/static/`

This folder contains front-end assets referenced by the pages (CSS/JS/images). It’s made public via the security config rule `/assets/**`.

## Java packages & classes

### 1) Application bootstrap

File:

- `src/main/java/com/eazybytes/eazyschool/EazySchoolApplication.java`

Responsibility:

- Standard Spring Boot entry point.

### 2) Controllers (MVC)

All controllers in this module are `@Controller` (server-side rendered MVC), not `@RestController`.

#### `HomeController`

- `@RequestMapping(value={"", "/", "home"})`
- Returns: `home.html`

#### `LoginController`

- `GET /login`
- Reads optional query params:
  - `error`
  - `logout`
- Sets `errorMessage` in the `Model` based on the parameters.
- Returns: `login.html`

This controller is tightly coupled to Spring Security config:

- Security config points `formLogin().loginPage("/login")` to this endpoint.
- On login failure, Spring Security redirects to `/login?error=true`.
- On logout success, security config redirects to `/login?logout=true`.

#### `DashboardController`

- `GET /dashboard`
- Receives `Authentication` as a method parameter.
- Writes into the model:
  - `username = authentication.getName()`
  - `roles = authentication.getAuthorities().toString()`
- Returns: `dashboard.html`

This endpoint is the primary “secured page” in this module.

#### `HolidaysController`

- `GET /holidays/{display}`
- Builds a list of `Holiday` objects and places subsets in the `Model`.
- Returns: `holidays.html`

This endpoint is configured as public (`/holidays/**`).

#### `ContactController`

Two relevant endpoints:

- `GET /contact`
  - adds a new `Contact` model object
  - returns `contact.html`

- `POST /saveMsg`
  - binds request form fields into a `Contact` object using `@ModelAttribute("contact")`
  - validates with `@Valid`
  - checks errors using `Errors`
  - on validation errors: returns `contact.html`
  - on success: calls `contactService.saveMessageDetails(contact)` and redirects back to `/contact`

This endpoint is explicitly permitted in security config.

## Spring Security configuration

### Where the security rules live

File:

- `src/main/java/com/eazybytes/eazyschool/config/ProjectSecurityConfig.java`

This class defines:

- `SecurityFilterChain`
- `UserDetailsService` (in-memory)
- `PasswordEncoder` (delegating)
- `CompromisedPasswordChecker` (Have I Been Pwned)

### Authorization rules

Configured in:

- `http.authorizeHttpRequests(...)`

Rules:

- `/dashboard` -> `authenticated()`
- public (`permitAll()`):
  - `/`, `/home`
  - `/holidays/**`
  - `/contact`, `/saveMsg`
  - `/courses`, `/about`
  - `/assets/**`
  - `/login/**`

Implications:

- You can browse most pages without logging in.
- `/dashboard` is the “protected” page that forces authentication.

### Form login configuration

The module explicitly configures form login:

- `.loginPage("/login")`
  - Uses your controller + `login.html` instead of Spring Security’s default login page.
- `.usernameParameter("username")`
- `.passwordParameter("password")`
  - These must match the names of the `<input>` fields in `login.html`.
- `.defaultSuccessUrl("/dashboard")`
  - After successful login, redirect to dashboard.
- `.failureUrl("/login?error=true")`
  - After failed login, redirect back to login page with a query param.

Important nuance:

- The config has injected `CustomAuthenticationSuccessHandler` and `CustomAuthenticationFailureHandler`, but it does not currently wire them into `.formLogin(...)` via `.successHandler(...)` / `.failureHandler(...)`.
  - So the active behavior comes from `defaultSuccessUrl` and `failureUrl`.
  - The handlers are available and could be used if you switch to handler-based customization.

### Logout configuration

Configured in:

- `.logout(...)`

Behavior:

- logout success redirect: `/login?logout=true`
- `invalidateHttpSession(true)`
- `clearAuthentication(true)`
- `deleteCookies("JSESSIONID")`

This demonstrates “clean logout” for session-based authentication.

### CSRF

- CSRF is disabled:
  - `http.csrf((csrf) -> csrf.disable())`

This simplifies POST-based flows like `/saveMsg`, but in a real production web app you would typically keep CSRF enabled.

### In-memory users

`userDetailsService()` defines two users:

- `user`
  - password: `{noop}EazyBytes@12345`
  - authority: `read`
- `admin`
  - password: `{bcrypt}$2a$12$...`
  - authority: `admin`

Because a delegating password encoder is used:

- `{noop}` is treated as plaintext
- `{bcrypt}` is treated as a bcrypt hash

### Password encoding

- `PasswordEncoderFactories.createDelegatingPasswordEncoder()`

### Compromised password checks

- `CompromisedPasswordChecker` bean backed by `HaveIBeenPwnedRestApiPasswordChecker`

This demonstrates adding password hygiene infrastructure. Whether it is actively enforced depends on how/where it is integrated.

## End-to-end request flows

### Flow A: open home page

1. Request `GET /home`.
2. Security config permits it.
3. `HomeController` returns `home.html`.

### Flow B: access protected page without login

1. Request `GET /dashboard`.
2. Requires authentication.
3. Spring Security redirects to `/login`.
4. `LoginController` returns `login.html`.

### Flow C: login success

1. User submits login form (POST to Spring Security’s login processing endpoint; the login page is `/login`).
2. Spring Security authenticates using the in-memory `UserDetailsService`.
3. On success:
   - redirects to `/dashboard`.
4. `DashboardController` renders `dashboard.html` with username/roles.

### Flow D: login failure

1. Wrong credentials submitted.
2. Spring Security authentication fails.
3. Redirect to `/login?error=true`.
4. `LoginController` sets an error message and returns `login.html`.

### Flow E: logout

1. User triggers logout (Spring Security logout endpoint).
2. Session is invalidated, authentication cleared, `JSESSIONID` removed.
3. Redirect to `/login?logout=true`.

## How to run / verify

Run the app and open it in a browser.

Suggested checks:

- Visit `/home` -> should load without login.
- Visit `/dashboard` -> should redirect to `/login`.
- Login as:
  - `user` / `EazyBytes@12345`
  - should redirect to `/dashboard`.
- Logout -> should redirect to `/login?logout=true`.

## What to look for in logs

With `org.springframework.security=TRACE`, you can observe:

- Redirects to `/login` when hitting `/dashboard`
- Authentication successes/failures
- Logout actions (session invalidation, cookie deletion)
