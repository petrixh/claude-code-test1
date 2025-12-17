# AGENTS.md

## Build Commands
- **Development**: `./mvnw` (default: spring-boot:run) or `./mvnw spring-boot:run`
- **Production Build**: `./mvnw -Pproduction package`
- **Test All**: `./mvnw test`
- **Single Test Class**: `./mvnw test -Dtest=TaskServiceTest`
- **Single Test Method**: `./mvnw test -Dtest=TaskServiceTest#tasks_are_stored_in_the_database_with_the_current_timestamp`

## Code Style Guidelines

### Import Organization
- Java imports: jakarta.*, org.*, com.* in that order
- Static imports: Use static imports for assertions and utilities

### Formatting & Types
- Java 21 syntax
- Use `@Nullable` annotation from org.jspecify.annotations for nullable types
- Classes: final for immutable classes, no final for entities/services
- Methods: Public modifiers always specified
- Fields: Private final for constructor injection dependencies

### Naming Conventions
- Classes: PascalCase (Task, TaskService, TaskListView)
- Methods: snake_case for test methods, camelCase for others
- Constants: UPPER_SNAKE_CASE
- Database: snake_case column names, PascalCase table names

### Architecture Patterns
- Feature-based package structure under com.example.vaadin.agentic.*
- Constructor dependency injection (no @Autowired on fields)
- Service methods: @Transactional for writes, @Transactional(readOnly = true) for reads
- Domain validation in entity setters with IllegalArgumentException

### Error Handling
- Validate domain logic in entity setters
- Throw IllegalArgumentException for validation failures
- Use AssertJ for test assertions with descriptive messages