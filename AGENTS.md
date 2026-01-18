# AGENTS.md

This file contains guidelines for agentic coding agents working in this repository.

## Build/Test/Lint Commands

```bash
# Build the project
mvn clean package

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=SqlExecutorServiceTest

# Run a specific test method
mvn test -Dtest=SqlExecutorServiceTest#testCreateTableAndSelect

# Run tests with coverage
mvn clean verify

# Run Spring Boot application
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## Code Style Guidelines

### Imports
- Standard Java imports (javax.*, org.springframework.*, org.slf4j.*, etc.)
- No static imports unless necessary
- Third-party imports (com.github.jsqlparser.*, io.github.resilience4j.*, cn.hutool.*)
- Group imports: java.* first, then javax.*, then third-party, then project imports

### Formatting & Indentation
- 4-space indentation (no tabs)
- Line length: 120 characters preferred
- Blank line between methods
- One statement per line
- Opening brace on same line for classes, methods, and control structures

### Types
- Java 1.8 source and target compatibility
- Use interface types for collections (List, Set, Map) over implementations
- Avoid raw types
- Use generics for type safety
- No Lombok - use explicit getters/setters

### Naming Conventions
- **Classes**: PascalCase (e.g., SqlExecutionService, GlobalExceptionHandler)
- **Methods**: camelCase starting with lowercase (e.g., executeSqlScript, validateScriptLength)
- **Private fields**: camelCase starting with lowercase (e.g., jdbcTemplate, securityValidator)
- **Constants**: UPPER_SNAKE_CASE (e.g., DEV_PROFILES, MAX_SCRIPT_LENGTH)
- **Local variables**: camelCase
- **Parameters**: camelCase with descriptive names (e.g., sqlScript, maxResultRows)
- **Packages**: all lowercase with dots (e.g., com.sql.executor.service)

### Dependency Injection
- Use @Autowired for field injection (current project convention)
- Services marked with @Service
- Controllers marked with @RestController
- Configuration classes marked with @Configuration
- DTOs are plain POJOs with validation annotations

### Error Handling
- Create custom exceptions extending RuntimeException or Exception
- Always log errors before re-throwing (logger.error with exception parameter)
- Use specific exception types in catch blocks
- Global exception handler uses @RestControllerAdvice
- Environment-aware error messages (check isDevelopmentEnvironment() before exposing details)
- Security violations: throw SqlSecurityException with clear message
- Execution errors: throw SqlExecutionException with cause

### Logging
- Use SLF4J (LoggerFactory.getLogger(ClassName.class))
- Log levels: INFO for important events, DEBUG for detailed info, ERROR for exceptions
- Include context in log messages (e.g., SQL script, affected rows, function names)
- Log exceptions with both message and stack trace: logger.error("message", exception)
- Use placeholders for variables: logger.debug("SQL Script: {}", sqlScript)

### Testing
- Use JUnit 5 (Jupiter) annotations: @Test, @BeforeEach, @SpringBootTest
- Use @TestPropertySource for test-specific configuration
- Test methods start with "test" prefix (e.g., testCreateTableAndSelect)
- Use static imports from org.junit.jupiter.Assertions.*
- Test with H2 database (configured in application-test.yml)
- Assert meaningful conditions: assertTrue, assertNotNull, assertEquals
- Test both happy paths and error cases

### Annotations
- Spring: @Service, @RestController, @Component, @Autowired, @Transactional, @RestControllerAdvice
- Validation: @NotBlank, @Size, @Valid
- Resilience4j: @RateLimiter, @CircuitBreaker
- Configuration: @ConfigurationProperties with prefix attribute

### Security
- SQL input validation using SqlSecurityValidator
- Use PreparedStatement (via JdbcTemplate) to prevent SQL injection
- Check function whitelist before execution
- Validate statement types against allowed types
- Detect dangerous keywords and functions
- Validate script length and complexity
- Never log sensitive data (passwords, tokens)

### Configuration
- Use @ConfigurationProperties for custom configuration
- Externalize configuration in application.yml
- Use environment variables with defaults: ${DB_URL:jdbc:postgresql://...}
- Configure limits: max-script-length, query-timeout, max-result-rows
- Set up rate limiting and circuit breaking via resilience4j

### API Response
- Use DTOs for requests/responses (SqlExecutionRequest, SqlExecutionResponse)
- Return ResponseEntity with appropriate HTTP status
- Include success flag, message, and data in responses
- Use fallback methods for rate limiting and circuit breaker
- Health check endpoint at /api/sql/health

### Class Structure
- Package declaration first
- Imports grouped by type
- Class annotation (@Service, @RestController, etc.)
- Logger as private static final field
- @Autowired fields
- Public methods first
- Private methods after public methods
- Order: fields -> constructors -> public methods -> private methods
