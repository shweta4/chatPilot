# JUnit Test Cases Guide

This document describes the JUnit test cases written for the Chat History Service.

## Test Structure

### Unit Tests (Mockito-based)

#### 1. `ChatSessionServiceTest.java`
**Location:** `src/test/java/com/chatagent/chathistory/service/ChatSessionServiceTest.java`

**Test Coverage:**
- ✅ Create session successfully
- ✅ Get sessions by user ID
- ✅ Return empty list when user has no sessions
- ✅ Update session name
- ✅ Update isFavorite flag
- ✅ Update both session name and isFavorite
- ✅ Throw exception when updating non-existent session
- ✅ Delete session successfully
- ✅ Throw exception when deleting non-existent session
- ✅ Get session by ID
- ✅ Throw exception when getting non-existent session
- ✅ Handle null session name in update request
- ✅ Handle null isFavorite in update request

**Key Features:**
- Uses `@ExtendWith(MockitoExtension.class)` for Mockito integration
- Mocks `ChatSessionRepository` to isolate service logic
- Tests all CRUD operations
- Validates error handling scenarios

#### 2. `ChatMessageServiceTest.java`
**Location:** `src/test/java/com/chatagent/chathistory/service/ChatMessageServiceTest.java`

**Test Coverage:**
- ✅ Create message successfully
- ✅ Create message with RAG context
- ✅ Throw exception when creating message for non-existent session
- ✅ Get messages by session ID successfully
- ✅ Return empty page when session has no messages
- ✅ Handle pagination correctly
- ✅ Throw exception when getting messages for non-existent session
- ✅ Create message with different sender types (USER/AI)

**Key Features:**
- Mocks both `ChatMessageRepository` and `ChatSessionService`
- Tests pagination functionality
- Validates RAG context handling
- Tests message creation with various scenarios

### Integration Tests

#### 3. `ChatSessionServiceIntegrationTest.java`
**Location:** `src/test/java/com/chatagent/chathistory/service/ChatSessionServiceIntegrationTest.java`

**Test Coverage:**
- ✅ Create and persist session in database
- ✅ Retrieve sessions from database
- ✅ Update session in database
- ✅ Delete session from database
- ✅ Handle concurrent session creation

**Key Features:**
- Uses `@DataJpaTest` for database testing
- Uses real database (in-memory H2 or configured test database)
- Tests actual persistence layer
- Validates database transactions

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=ChatSessionServiceTest
mvn test -Dtest=ChatMessageServiceTest
mvn test -Dtest=ChatSessionServiceIntegrationTest
```

### Run Tests with Coverage
```bash
mvn test jacoco:report
```

### Run Tests in IDE
- **IntelliJ IDEA**: Right-click on test class → Run
- **Eclipse**: Right-click on test class → Run As → JUnit Test
- **VS Code**: Use Java Test Runner extension

## Test Configuration

### Test Properties
**File:** `src/test/resources/application-test.properties`

```properties
# Uses H2 in-memory database for testing
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop
```

### Adding H2 Database for Tests (Optional)

If you want to run integration tests with H2, add this to `pom.xml`:

```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

## Test Examples

### Example 1: Create Session Test
```java
@Test
void testCreateSession_Success() {
    // Given
    CreateSessionRequest request = new CreateSessionRequest();
    request.setUserId("user123");
    
    when(sessionRepository.save(any(ChatSession.class)))
        .thenReturn(mockSession);
    
    // When
    SessionResponse response = chatSessionService.createSession(request);
    
    // Then
    assertNotNull(response);
    assertEquals("user123", response.getUserId());
    verify(sessionRepository, times(1)).save(any(ChatSession.class));
}
```

### Example 2: Create Message with Context Test
```java
@Test
void testCreateMessage_WithRetrievedContext() {
    // Given
    CreateMessageRequest request = new CreateMessageRequest();
    request.setSender("AI");
    request.setContent("Response");
    request.setRetrievedContext(contextMap);
    
    // When
    MessageResponse response = chatMessageService.createMessage(sessionId, request);
    
    // Then
    assertNotNull(response.getRetrievedContext());
    assertEquals(0.95, response.getRetrievedContext().get("relevance"));
}
```

## Test Best Practices Used

### ✅ **AAA Pattern (Arrange-Act-Assert)**
- **Arrange**: Set up test data and mocks
- **Act**: Execute the method under test
- **Assert**: Verify the results

### ✅ **Clear Test Names**
- Use descriptive test method names
- Include `@DisplayName` annotations for better readability

### ✅ **Isolated Tests**
- Each test is independent
- Uses mocks to isolate dependencies
- No shared state between tests

### ✅ **Comprehensive Coverage**
- Happy path scenarios
- Error handling scenarios
- Edge cases (null values, empty lists)
- Boundary conditions

### ✅ **Proper Mocking**
- Mock external dependencies (repositories)
- Verify interactions with mocks
- Use `@InjectMocks` for service under test

## Adding More Tests

### To add a new test case:

1. **Create test method:**
```java
@Test
@DisplayName("Should [expected behavior]")
void testMethodName_Scenario() {
    // Arrange
    // Act
    // Assert
}
```

2. **Follow naming convention:**
- Method: `test[MethodName]_[Scenario]`
- Example: `testCreateSession_WhenUserIdIsNull`

3. **Use appropriate assertions:**
- `assertEquals()` - Check equality
- `assertNotNull()` - Check not null
- `assertTrue()/assertFalse()` - Check boolean conditions
- `assertThrows()` - Check exceptions

## Troubleshooting

### Issue: Tests fail with "No bean found"
**Solution:** Make sure `@ExtendWith(MockitoExtension.class)` is present for unit tests

### Issue: Integration tests fail
**Solution:** 
1. Check if H2 dependency is added (optional)
2. Or configure test database in `application-test.properties`
3. Ensure `@DataJpaTest` is used for JPA tests

### Issue: Mocks not working
**Solution:** 
- Verify `@Mock` annotations on dependencies
- Verify `@InjectMocks` on service under test
- Check that `@ExtendWith(MockitoExtension.class)` is present

## Test Coverage Goals

Current coverage includes:
- ✅ Service layer business logic
- ✅ CRUD operations
- ✅ Error handling
- ✅ Edge cases
- ✅ Data transformation (DTOs)

Future enhancements could include:
- Controller layer tests (REST endpoints)
- Filter tests (API key, rate limiting)
- Repository layer tests
- Exception handler tests

