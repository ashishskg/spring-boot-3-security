# Spring Boot / Spring Security Annotation Guide (This Workspace)

This repository contains multiple Spring Boot applications. The same set of Spring, Spring Security, Spring Web, JPA, and Lombok annotations repeat across modules.

The goal of this document is to explain:
- what each annotation does,
- where it is typically used,
- and why it exists in this codebase.

## Spring Boot core

### `@SpringBootApplication`
- **What it does**
  - Convenience annotation that combines:
    - `@SpringBootConfiguration` (a specialization of `@Configuration`)
    - `@EnableAutoConfiguration`
    - `@ComponentScan`
- **Where used**
  - On the main application class (the one with `public static void main`).
- **Why used**
  - Bootstraps the application with sensible defaults and enables component scanning.

### `@ComponentScan`
- **What it does**
  - Tells Spring where to scan for components (`@Component`, `@Service`, etc.).
- **Where used**
  - Implicitly via `@SpringBootApplication` or explicitly in some modules.
- **Why used**
  - Ensures controllers/services/configs are discovered.

### `@Configuration`
- **What it does**
  - Marks a class as a source of Spring bean definitions.
- **Where used**
  - Security configuration classes (e.g., `SecurityConfig`).
  - Other infrastructure config classes.
- **Why used**
  - Central place to declare beans and define security/web infrastructure.

### `@Bean`
- **What it does**
  - Registers the return value of a method as a Spring-managed bean.
- **Where used**
  - Security: `SecurityFilterChain`, password encoders, CORS configuration, etc.
- **Why used**
  - Allows wiring framework objects through Spring IoC.

### `@Component`
- **What it does**
  - Marks a class for component scanning; Spring creates and manages its instance.
- **Where used**
  - Generic components like filters, handlers, and utilities.
- **Why used**
  - Lets you inject the class wherever it’s needed.

### `@Order`
- **What it does**
  - Sets precedence/order when multiple beans of the same type exist (common with multiple `SecurityFilterChain` beans or filters).
- **Where used**
  - Security-related configuration in some modules.
- **Why used**
  - Guarantees predictable ordering.

## Spring Web (MVC / REST)

### `@RestController`
- **What it does**
  - Marks the class as a web controller where return values are written directly to the HTTP response body.
  - Equivalent to `@Controller` + `@ResponseBody`.
- **Where used**
  - API controllers such as `AccountController`, `BalanceController`, etc.
- **Why used**
  - Simplifies REST endpoint implementation.

### `@Controller`
- **What it does**
  - Marks the class as a Spring MVC controller (often returns views/templates rather than raw JSON/text).
- **Where used**
  - Thymeleaf / server-rendered UI modules.
- **Why used**
  - Used when you want view resolution instead of response-body.

### `@RequestMapping`
- **What it does**
  - Maps HTTP requests to controller classes/methods.
- **Where used**
  - Sometimes at class level for common prefix; method-level mapping can use composed variants.

### `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`
- **What they do**
  - HTTP method-specific shortcuts for `@RequestMapping(method=...)`.
- **Where used**
  - Controller methods.
- **Why used**
  - Clear, concise endpoint definitions.

### `@RequestBody`
- **What it does**
  - Binds the HTTP request body to a Java object (JSON/XML) using message converters.
- **Where used**
  - API endpoints that accept input models/DTOs.

### `@PathVariable` / `@RequestParam`
- **What they do**
  - Bind URI path segments (`/users/{id}`) or query params (`?page=1`) to method parameters.

### `@ResponseStatus`
- **What it does**
  - Controls HTTP status code returned from a handler method or exception.

## Dependency Injection

### `@Autowired`
- **What it does**
  - Injects a Spring-managed bean.
- **Where used**
  - Field/constructor/setter injection depending on module style.
- **Why used**
  - Wires controllers to services, services to repositories, config classes to framework beans.

> Note: Constructor injection is generally preferred (often generated via Lombok `@RequiredArgsConstructor`).

### `@Qualifier`
- **What it does**
  - Selects which bean to inject when multiple candidates exist.

### `@Value`
- **What it does**
  - Injects property values from `application.properties` / environment.

## Spring Data / Persistence (JPA)

### `@Entity`
- **What it does**
  - Marks a class as a JPA entity mapped to a database table.
- **Where used**
  - Domain model classes such as `Customer`, `AccountTransactions`, etc.

### `@Table(name = "...")`
- **What it does**
  - Customizes table name and table-level metadata.

### `@Id`
- **What it does**
  - Marks the primary key field.

### `@GeneratedValue`
- **What it does**
  - Configures how primary key values are generated.

### `@Column`
- **What it does**
  - Customizes column mapping (name, nullable, length, etc.).

### Relationship annotations
- **`@OneToMany`, `@ManyToOne`, `@OneToOne`, `@ManyToMany`**
  - Define entity relationships.
- **`@JoinColumn`, `@JoinTable`**
  - Control foreign key / join table mapping.

### `@Repository`
- **What it does**
  - Marks a class/interface as a persistence component.
  - Enables exception translation (converts low-level persistence exceptions to Spring’s `DataAccessException` hierarchy).
- **Where used**
  - Spring Data repository interfaces (e.g., `CustomerRepository`).

## Spring Security

### `@EnableWebSecurity`
- **What it does**
  - Enables Spring Security’s web security support.
  - In Spring Security 6 / Spring Boot 3, security is largely configured by exposing beans like `SecurityFilterChain`.
- **Where used**
  - Security config modules (some modules rely on auto-config + `SecurityFilterChain` only).

### `SecurityFilterChain` (bean)
- **What it is**
  - The filter chain used by Spring Security to secure HTTP requests.
- **Where used**
  - Defined as a `@Bean` in security config classes.
- **Why used**
  - Central, explicit way to define security rules in Spring Security 6.

### `HttpSecurity` (DSL)
- **What it is**
  - Fluent DSL used to configure:
    - authorization rules (`authorizeHttpRequests`)
    - authentication mechanisms (form login, http basic, oauth2 login)
    - CSRF/CORS/session management

### `@EnableMethodSecurity`
- **What it does**
  - Enables method-level security annotations such as `@PreAuthorize`.
- **Where used**
  - Method-level security module(s).

### `@PreAuthorize` / `@PostAuthorize`
- **What they do**
  - Use Spring Expression Language (SpEL) to enforce authorization rules before/after a method invocation.
- **Where used**
  - Service or controller methods in method-security modules.
- **Why used**
  - Fine-grained authorization beyond URL patterns.

### Custom filters
- **Typical pattern**
  - Implement a `OncePerRequestFilter` or similar, register in the chain, and control order relative to built-in filters.

## Lombok (compile-time code generation)

### `@Getter` / `@Setter`
- **What they do**
  - Generate getters/setters.

### `@NoArgsConstructor` / `@AllArgsConstructor` / `@RequiredArgsConstructor`
- **What they do**
  - Generate constructors.
- **Why used**
  - Often used for constructor injection and JPA entity requirements.

## Testing

### `@SpringBootTest`
- **What it does**
  - Boots the full Spring context for integration tests.

## Notes
- Not every annotation above will appear in every module, but they are common across Spring Boot 3 + Spring Security training projects.
- If you want, I can expand this doc to include a per-module section showing exact annotation usage and file references.
