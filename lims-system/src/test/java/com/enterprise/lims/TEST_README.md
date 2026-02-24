# LIMS System - Test Suite Documentation

This document provides an overview of the test suite for the Laboratory Information Management System (LIMS).

## Test Structure

The test suite is organized into three main categories:

### 1. Service Layer Tests (`service/`)
Unit tests for business logic and service implementations.

#### PatientServiceTest.java
Tests for patient management service operations.

**Coverage:**
- Create patient with validation
- Update patient details
- Retrieve patient by UUID and MRN
- Search and pagination
- Soft delete operations
- Activate/Deactivate patients
- MRN generation
- Data validation (email format, date of birth, required fields)
- Duplicate detection (MRN and email)
- Statistics calculation

**Test Count:** 25+ test cases

**Key Features Tested:**
- Happy path scenarios
- Error handling (ResourceNotFoundException, DuplicateResourceException, ValidationException)
- Edge cases (empty search, invalid data)
- Business logic validation

#### UserServiceTest.java
Tests for user management and authentication features.

**Coverage:**
- User existence checks (username, email, employee ID)
- User retrieval operations
- User search and filtering
- Role management
- Account status (active/inactive, locked/unlocked)
- Failed login attempts tracking
- UserDetails implementation
- Multi-role support

**Test Count:** 25+ test cases

**Key Features Tested:**
- User repository interactions
- Role assignment and removal
- Account locking mechanism
- Failed login attempt tracking
- User authorities from roles

---

### 2. Repository Layer Tests (`repository/`)
Integration tests for database operations and custom queries.

#### PatientRepositoryTest.java
Integration tests for patient repository using H2 in-memory database.

**Coverage:**
- CRUD operations
- Custom finder methods (by UUID, MRN, email)
- Soft delete filtering
- Active/inactive patient filtering
- Full-text search across multiple fields
- Pagination support
- Case-insensitive search
- Index usage verification

**Test Count:** 20+ test cases

**Key Features Tested:**
- JPA repository methods
- Custom JPQL queries
- Database constraints
- Pagination and sorting
- Search performance

**Annotations Used:**
- `@DataJpaTest` - Configures JPA test slice
- `@ActiveProfiles("test")` - Uses test profile
- Uses H2 in-memory database for fast testing

#### UserRepositoryTest.java
Integration tests for user repository and role associations.

**Coverage:**
- User CRUD operations
- Username and email uniqueness
- Employee ID validation
- Role associations (ManyToMany)
- Custom search queries
- User filtering by role
- Deleted user filtering
- Account status management

**Test Count:** 20+ test cases

**Key Features Tested:**
- JPA entity relationships
- Custom JPQL queries with joins
- Database indexing
- Cascade operations
- Fetch strategies

---

### 3. Controller Layer Tests (`controller/`)
Web layer tests for REST API endpoints.

#### AuthControllerTest.java
Tests for authentication and authorization endpoints.

**Coverage:**
- User login with JWT generation
- User registration (admin only)
- Token refresh
- Token validation
- User logout
- Password change
- Password reset flow
- Account unlocking (admin only)
- CSRF protection
- Request validation

**Test Count:** 20+ test cases

**Key Features Tested:**
- HTTP request/response handling
- Security annotations (`@PreAuthorize`)
- JWT token handling
- Request body validation
- Error responses (400, 401, 403)
- Content-Type validation
- Authorization header parsing

**Annotations Used:**
- `@WebMvcTest(AuthController.class)` - Tests only web layer
- `@WithMockUser` - Simulates authenticated user
- Uses MockMvc for HTTP testing

---

## Test Technologies

### Core Testing Framework
- **JUnit 5 (Jupiter)** - Modern testing framework with improved annotations and assertions
- **Mockito** - Mocking framework for unit tests
- **AssertJ** - Fluent assertion library for readable test code
- **Spring Boot Test** - Comprehensive testing support for Spring applications

### Test Annotations

#### Unit Tests (Service Layer)
```java
@ExtendWith(MockitoExtension.class)  // Enable Mockito
@DisplayName("Test Suite Name")      // Readable test suite name
@Mock                                 // Create mock objects
@InjectMocks                          // Inject mocks into tested class
```

#### Integration Tests (Repository Layer)
```java
@DataJpaTest                          // JPA test slice
@ActiveProfiles("test")               // Use test configuration
@Autowired                            // Inject real beans
```

#### Web Layer Tests (Controller Layer)
```java
@WebMvcTest(ControllerClass.class)   // Web layer test slice
@MockBean                             // Mock service dependencies
@WithMockUser                         // Simulate authenticated user
@WithMockUser(roles = "ADMIN")        // Simulate admin user
```

### Test Naming Convention

All tests follow the pattern:
```java
@Test
@DisplayName("Should [expected behavior] when [condition]")
void shouldDoSomethingWhenConditionMet() {
    // Given - Test setup
    // When - Action being tested
    // Then - Assertions
}
```

---

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=PatientServiceTest
```

### Run Tests with Coverage
```bash
mvn test jacoco:report
```

### Run Integration Tests Only
```bash
mvn test -Dtest=*RepositoryTest
```

### Run Unit Tests Only
```bash
mvn test -Dtest=*ServiceTest,*ControllerTest
```

---

## Test Configuration

### Test Properties
Location: `src/test/resources/application-test.properties`

**Key Configurations:**
- H2 in-memory database with PostgreSQL compatibility
- JPA auto DDL creation for each test
- Debug logging for SQL and security
- Test JWT secret and expiration
- Disabled mail server for testing

### Database Setup
- **Database**: H2 in-memory (PostgreSQL mode)
- **DDL**: `create-drop` (recreated for each test class)
- **Data**: Test data created in `@BeforeEach` methods
- **Isolation**: Each test class gets a fresh database

---

## Test Coverage Summary

### Service Layer Tests
- **PatientServiceTest**: ~25 tests covering all CRUD operations, validation, and business logic
- **UserServiceTest**: ~25 tests covering user management, roles, and account status

### Repository Layer Tests
- **PatientRepositoryTest**: ~20 tests covering database operations and custom queries
- **UserRepositoryTest**: ~20 tests covering user persistence and role associations

### Controller Layer Tests
- **AuthControllerTest**: ~20 tests covering authentication endpoints and security

**Total Test Cases**: 110+ comprehensive test cases

---

## Best Practices Demonstrated

### 1. Test Isolation
- Each test is independent and can run in any order
- `@BeforeEach` sets up fresh test data
- No shared state between tests

### 2. Comprehensive Coverage
- Happy path scenarios
- Error cases and exceptions
- Edge cases and boundary conditions
- Security and authorization

### 3. Readable Tests
- Clear test names with `@DisplayName`
- Given-When-Then structure
- AssertJ fluent assertions
- Meaningful variable names

### 4. Proper Mocking
- Service tests mock repository and dependencies
- Controller tests mock service layer
- Repository tests use real database (H2)

### 5. Performance
- Fast execution (in-memory database)
- Parallel test execution supported
- Minimal Spring context loading

---

## Extending the Test Suite

### Adding New Service Tests
1. Create test class with `@ExtendWith(MockitoExtension.class)`
2. Mock dependencies with `@Mock`
3. Use `@InjectMocks` for service under test
4. Follow Given-When-Then pattern

### Adding New Repository Tests
1. Create test class with `@DataJpaTest`
2. Add `@ActiveProfiles("test")`
3. Inject repository with `@Autowired`
4. Use `TestEntityManager` for setup if needed

### Adding New Controller Tests
1. Create test class with `@WebMvcTest(YourController.class)`
2. Mock service dependencies with `@MockBean`
3. Use `MockMvc` for HTTP requests
4. Add `@WithMockUser` for authenticated endpoints

---

## Common Assertions

### AssertJ Examples
```java
// Object assertions
assertThat(result).isNotNull();
assertThat(result.getName()).isEqualTo("John");

// Collection assertions
assertThat(list).hasSize(5);
assertThat(list).contains(item);
assertThat(list).isEmpty();

// Exception assertions
assertThatThrownBy(() -> service.method())
    .isInstanceOf(NotFoundException.class)
    .hasMessageContaining("not found");

// Boolean assertions
assertThat(result).isTrue();
assertThat(user.isActive()).isFalse();
```

### Mockito Verification
```java
// Verify method was called
verify(repository).save(any(Patient.class));

// Verify exact parameters
verify(service).createUser(eq("john"), anyString());

// Verify number of calls
verify(repository, times(2)).findById(anyLong());

// Verify no interactions
verify(repository, never()).delete(any());
```

---

## Troubleshooting

### Tests Fail with "Unable to find @SpringBootConfiguration"
- Ensure `@SpringBootTest` has correct configuration
- Check that main application class is in parent package

### H2 Database Errors
- Verify H2 dependency in pom.xml test scope
- Check application-test.properties configuration
- Ensure MODE=PostgreSQL for compatibility

### Security Tests Fail
- Add `@WithMockUser` for authenticated endpoints
- Use `@WithMockUser(roles = "ADMIN")` for admin endpoints
- Include `.with(csrf())` in MockMvc requests

### Mockito Errors
- Verify `@ExtendWith(MockitoExtension.class)` is present
- Check that mocks are initialized before use
- Use `@Mock` and `@InjectMocks` correctly

---

## Next Steps

### Recommended Additional Tests
1. **Integration Tests**: End-to-end tests with TestContainers
2. **Performance Tests**: Load testing for critical endpoints
3. **Security Tests**: Penetration testing and vulnerability scanning
4. **API Contract Tests**: Ensure API compatibility
5. **Mutation Tests**: Verify test quality with PIT

### Code Coverage Goals
- **Line Coverage**: > 80%
- **Branch Coverage**: > 75%
- **Method Coverage**: > 85%
- **Class Coverage**: > 90%

---

## Resources

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [AssertJ Documentation](https://assertj.github.io/doc/)
- [Spring Boot Testing](https://spring.io/guides/gs/testing-web/)
- [Spring Security Testing](https://docs.spring.io/spring-security/reference/servlet/test/index.html)

---

**Version**: 1.0.0
**Last Updated**: February 2024
**Author**: LIMS Development Team
