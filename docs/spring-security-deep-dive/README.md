# Spring Security Deep Dive (14 Applications)

This folder contains a very detailed, app-by-app deep dive of the Spring Security examples in this repository.

## How this documentation is organized

- One Markdown file per application, named with a numeric prefix to preserve ordering.
- Each app document follows the same structure:
  - What this app demonstrates
  - Module layout (packages)
  - Key Spring Security configuration (filter chain, authentication, authorization)
  - Controllers/endpoints and request flows
  - Data layer (entities + repositories)
  - Cross-cutting components (filters, handlers, events)
  - How to run / how to verify

## Application index

### Backend Projects

- [01 - Getting Started](01-backend-app-01-getting-started.md)
- [02 - Default Configuration](02-backend-app-02-default-configuration.md)
- [03 - In-Memory Configuration](03-backend-app-03-in-memory-configuration.md)
- [04 - Manage User (Database)](04-backend-app-04-manage-user-database.md)
- [05 - Authentication Provider](05-backend-app-06-authentication-provider.md)
- [06 - Thymeleaf Customization](06-backend-app-07-customization-thymeleaf.md)
- [07 - Form Login Configuration](07-backend-app-07-form-login-configuration.md)
- [08 - Authorization](08-backend-app-09-authorization.md)
- [09 - Custom Filters](09-backend-app-10-custom-filters.md)
- [10 - OAuth2 Social Login](10-backend-app-14-oauth2-social-login.md)

### FullStack Projects (Spring Boot + Angular)

- [11 - CORS + CSRF](11-fullstack-app-08-cors-csrf.md)
- [12 - JWT](12-fullstack-app-11-jwt.md)
- [13 - Method Level Security](13-fullstack-app-12-method-level.md)
- [14 - OAuth2 / OIDC with Keycloak](14-fullstack-app-15-oauth2-keycloak.md)
