# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

This project uses Maven with the Maven Wrapper (no system Maven required).

- **Build**: `./mvnw clean compile`
- **Run application**: `./mvnw spring-boot:run` (starts on default port 8080)
- **Package**: `./mvnw clean package`
- **Run tests**: `./mvnw test`
- **Run single test**: `./mvnw test -Dtest=ClassName#methodName`

## Project Structure

- **Spring Boot 4.0.1** with Java 25
- **Base package**: `com.skirja.todo`
- **Entry point**: [TodoApplication.java](src/main/java/com/skirja/todo/TodoApplication.java)

Source layout follows standard Maven structure:
- `src/main/java/com/skirja/todo/` - Java source code
- `src/main/resources/` - Configuration files (application.properties, static assets)
- `src/test/java/com/skirja/todo/` - Test code

## Dependencies

- `spring-boot-starter` - Core Spring Boot functionality
- `spring-boot-starter-web` - Web layer (REST, embedded Tomcat)
- `spring-boot-starter-test` - Testing support (JUnit 5)
- `mysql-connector-j` - MySQL JDBC driver (runtime scope)
- `spring-boot-starter-data-jpa` - JPA/Hibernate for database operations (add when using repository layer)

## Coding Best Practices

### MVC Architecture

Follow standard Spring MVC layer separation:

```
com.skirja.todo/
├── controller/     @RestController / @Controller - HTTP endpoints
├── service/        @Service - Business logic
├── repository/     @Repository - Data access (JPA/JDBC)
├── model/          @Entity / @Table - Domain models
├── dto/            Data Transfer Objects for API
├── exception/      Custom exceptions and @ControllerAdvice
└── config/         @Configuration beans
```

**Flow**: Controller → Service → Repository → Database

### Annotations

Always prefer annotations over XML configuration:

| Layer | Key Annotations |
|-------|----------------|
| Controller | `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping`, `@RequestBody`, `@PathVariable`, `@RequestParam`, `@ResponseStatus`, `@Valid` |
| Service | `@Service`, `@Transactional` |
| Repository | `@Repository`, extends `JpaRepository` or `CrudRepository` |
| Model | `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column`, `@OneToMany`, `@ManyToOne`, `@JoinColumn` |
| General | `@Autowired` (constructor injection preferred), `@Component`, `@Configuration`, `@Bean`, `@Value`, `@Profile` |

**Constructor injection is mandatory** - use `final` fields with constructor-based `@Autowired`:

```java
@Service
public class TodoService {
    private final TodoRepository repository;

    @Autowired  // Optional since Spring 4.3 with single constructor
    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }
}
```

### OOP Principles

1. **Encapsulation**: Fields should be `private`. Use getters/setters or package-private for domain models.
2. **Interface Segregation**: Define interfaces for services (`interface TodoService`, `class TodoServiceImpl`).
3. **Dependency Inversion**: Depend on abstractions (interfaces), not concrete implementations.
4. **Single Responsibility**: Each class should have one reason to change.
5. **Immutability**: Prefer `final` fields where possible.

### Additional Guidelines

- Use Lombok annotations (`@Data`, `@Builder`, `@RequiredArgsConstructor`, `@AllArgsConstructor`) to reduce boilerplate.
- Use `@Valid` with `@Validated` for request validation.
- Return `ResponseEntity<?>` from controllers for proper HTTP status control.
- Handle exceptions globally with `@ControllerAdvice`.
- Use `@Transactional(readOnly = true)` for read-only database operations.
