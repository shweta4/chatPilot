# ApiKeyAuthenticationFilter.java - Detailed Explanation

## Overview

The `ApiKeyAuthenticationFilter` is a **Spring Boot security filter** that implements **API key-based authentication**. It acts as a **gatekeeper** that validates every incoming request by checking for a valid API key in the `X-API-KEY` header before allowing access to protected endpoints.

---

## How It Works - Step by Step

### 1. **Filter Registration & Order**

```java
@Component
@Order(1)
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter
```

- **`@Component`**: Makes it a Spring-managed bean, automatically registered in the filter chain
- **`@Order(1)`**: Executes **first** (before rate limiting filter which has `@Order(2)`)
- **`OncePerRequestFilter`**: Ensures the filter runs exactly once per HTTP request

**Filter Execution Order:**
```
HTTP Request
    ↓
[ApiKeyAuthenticationFilter] (@Order(1)) ← YOU ARE HERE
    ↓
[RateLimitFilter] (@Order(2))
    ↓
[Controller] → Business Logic
    ↓
HTTP Response
```

---

### 2. **API Key Configuration**

```java
private static final String API_KEY_HEADER = "X-API-KEY";

@Value("${app.api.key}")
private String masterApiKey;
```

**Configuration:**
- **Header Name**: `X-API-KEY` (constant, never changes)
- **Master API Key**: Loaded from `application.properties` or environment variable
- **From `application.properties`**:
  ```properties
  app.api.key=k0RIL9mqJAULUYdAS6xPkOwldBcItRMD
  ```
- **From Environment Variable**:
  ```bash
  API_KEY=your_secret_api_key_here
  ```

The master API key is the "password" that clients must provide to access the API.

---

### 3. **Request Processing Flow**

```java
protected void doFilterInternal(HttpServletRequest request, 
                                HttpServletResponse response, 
                                FilterChain filterChain) {
    
    // Step 1: Check if path should bypass authentication
    String requestPath = request.getRequestURI();
    if (isPublicPath(requestPath)) {
        filterChain.doFilter(request, response);  // Skip authentication
        return;
    }
    
    // Step 2: Extract API key from header
    String apiKey = request.getHeader("X-API-KEY");
    
    // Step 3: Validate API key
    if (apiKey == null || apiKey.isBlank()) {
        // Missing API key → Reject
        sendError(response, 401, "Missing X-API-KEY header");
        return;
    }
    
    if (!masterApiKey.equals(apiKey)) {
        // Invalid API key → Reject
        sendError(response, 401, "Invalid API key");
        return;
    }
    
    // Step 4: API key valid → Allow request
    filterChain.doFilter(request, response);
}
```

**Flow Diagram:**
```
Request arrives
    ↓
Check request path
    ↓
    ├─→ Public path? (Swagger, docs) ──YES──→ Skip auth → Allow
    │
    └─→ Public path? ──NO──→ Continue
           ↓
    Extract X-API-KEY header
           ↓
           ├─→ Header missing? ──YES──→ Reject (401)
           │
           └─→ Header missing? ──NO──→ Continue
                  ↓
           Compare with master API key
                  ↓
                  ├─→ Keys match? ──YES──→ Allow request → Continue
                  │
                  └─→ Keys match? ──NO──→ Reject (401)
```

---

### 4. **Public Endpoints (Bypass Authentication)**

```java
// Skip authentication for Swagger/OpenAPI endpoints
if (requestPath.startsWith("/swagger-ui") || 
    requestPath.startsWith("/v3/api-docs") ||
    requestPath.equals("/swagger-ui.html") ||
    requestPath.equals("/")) {
    filterChain.doFilter(request, response);
    return;
}
```

**Why this is useful:**
- **Swagger UI**: Documentation interface should be accessible without API key
- **OpenAPI Docs**: API specification endpoint (`/v3/api-docs`)
- **Root path**: Health check or landing page

**Protected vs Public:**
```
✅ Public (No API key needed):
   - http://localhost:8080/
   - http://localhost:8080/swagger-ui.html
   - http://localhost:8080/v3/api-docs
   - http://localhost:8080/swagger-ui/*

🔒 Protected (API key required):
   - http://localhost:8080/api/v1/sessions
   - http://localhost:8080/api/v1/sessions/*/messages
   - All other endpoints
```

---

### 5. **API Key Validation**

#### **Step 1: Check if Header Exists**

```java
String apiKey = request.getHeader(API_KEY_HEADER);

if (apiKey == null || apiKey.isBlank()) {
    // Missing API key
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  // 401
    response.setContentType("application/json");
    response.getWriter().write("{\"error\":\"Missing X-API-KEY header\"}");
    return;
}
```

**What happens:**
- Extracts `X-API-KEY` header from request
- Checks if header is `null` or empty/blank
- If missing → Returns **401 Unauthorized**

**Example - Missing API Key:**
```bash
curl http://localhost:8080/api/v1/sessions
# Response: 401 Unauthorized
# {"error":"Missing X-API-KEY header"}
```

#### **Step 2: Validate API Key**

```java
if (!masterApiKey.equals(apiKey)) {
    // Invalid API key
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  // 401
    response.setContentType("application/json");
    response.getWriter().write("{\"error\":\"Invalid API key\"}");
    return;
}
```

**What happens:**
- Compares provided API key with master API key
- Uses **exact string matching** (case-sensitive)
- If doesn't match → Returns **401 Unauthorized**

**Example - Invalid API Key:**
```bash
curl -H "X-API-KEY: wrong_key" http://localhost:8080/api/v1/sessions
# Response: 401 Unauthorized
# {"error":"Invalid API key"}
```

**Example - Valid API Key:**
```bash
curl -H "X-API-KEY: k0RIL9mqJAULUYdAS6xPkOwldBcItRMD" \
     http://localhost:8080/api/v1/sessions
# Response: 200 OK (or appropriate response)
```

---

### 6. **Security Features**

#### **✅ String Comparison**
```java
masterApiKey.equals(apiKey)
```

- Uses `.equals()` for **secure string comparison**
- **Case-sensitive**: `ABC123` ≠ `abc123`
- Prevents timing attacks (though `.equals()` has constant-time comparison)

#### **✅ Early Rejection**
- Rejects unauthorized requests **before** they reach controllers
- Saves processing resources (doesn't execute business logic)
- Prevents information leakage

#### **✅ Consistent Error Messages**
- Different messages for missing vs invalid keys (helps debugging)
- Standardized JSON error format
- Proper HTTP status codes (401 Unauthorized)

---

## Complete Request Flow Example

### Scenario 1: Valid Request with API Key

```
1. Client sends request:
   POST http://localhost:8080/api/v1/sessions
   Headers: X-API-KEY: k0RIL9mqJAULUYdAS6xPkOwldBcItRMD
   Body: {"user_id": "user123"}

2. ApiKeyAuthenticationFilter:
   ✓ Path is /api/v1/sessions (protected)
   ✓ X-API-KEY header present
   ✓ API key matches master key
   → Allow request → Continue to next filter

3. RateLimitFilter:
   ✓ Rate limit check passes
   → Continue to controller

4. SessionController:
   ✓ Process request
   → Return 201 Created with session data
```

### Scenario 2: Request without API Key

```
1. Client sends request:
   POST http://localhost:8080/api/v1/sessions
   Headers: (no X-API-KEY header)
   Body: {"user_id": "user123"}

2. ApiKeyAuthenticationFilter:
   ✓ Path is /api/v1/sessions (protected)
   ✗ X-API-KEY header missing
   → Return 401 Unauthorized
   → Response: {"error":"Missing X-API-KEY header"}
   
3. Request stops here (never reaches controller)
```

### Scenario 3: Request with Invalid API Key

```
1. Client sends request:
   POST http://localhost:8080/api/v1/sessions
   Headers: X-API-KEY: wrong_key_12345
   Body: {"user_id": "user123"}

2. ApiKeyAuthenticationFilter:
   ✓ Path is /api/v1/sessions (protected)
   ✓ X-API-KEY header present
   ✗ API key doesn't match master key
   → Return 401 Unauthorized
   → Response: {"error":"Invalid API key"}
   
3. Request stops here (never reaches controller)
```

### Scenario 4: Public Endpoint (Swagger)

```
1. Client accesses:
   GET http://localhost:8080/swagger-ui.html
   Headers: (no X-API-KEY needed)

2. ApiKeyAuthenticationFilter:
   ✓ Path is /swagger-ui.html (public endpoint)
   → Skip authentication
   → Allow request → Continue to controller

3. Swagger UI loads normally
```

---

## Error Responses

### Missing API Key
```json
HTTP/1.1 401 Unauthorized
Content-Type: application/json

{
  "error": "Missing X-API-KEY header"
}
```

### Invalid API Key
```json
HTTP/1.1 401 Unauthorized
Content-Type: application/json

{
  "error": "Invalid API key"
}
```

---

## Security Considerations

### ✅ **Strengths:**

1. **Simple & Fast**: Lightweight authentication mechanism
2. **Easy to Implement**: Minimal configuration required
3. **HTTP Header Based**: Standard approach for API authentication
4. **Environment Variable Support**: Keys can be set securely via env vars
5. **Public Endpoint Exclusion**: Allows documentation access without auth

### ⚠️ **Limitations & Best Practices:**

1. **Single Master Key**: All clients share the same key
   - **Better**: Implement per-client API keys with database storage
   - **Current**: Simple but less scalable

2. **No Key Rotation**: Changing the key requires application restart
   - **Better**: Support multiple keys or key versioning

3. **No Expiration**: Keys never expire
   - **Better**: Add expiration dates and key rotation

4. **No Key Revocation**: Cannot revoke a key without restarting
   - **Better**: Store keys in database with active/inactive flags

5. **Transport Security**: API keys sent over HTTP are visible
   - **Best Practice**: Always use HTTPS in production
   - **Current**: Works over HTTP (development only)

6. **Logging**: Invalid attempts are logged (good for monitoring)
   - **Better**: Could add rate limiting for failed attempts

---

## Integration with Other Filters

### Filter Chain Execution:

```
┌─────────────────────────────────────────────┐
│  HTTP Request arrives                       │
└──────────────┬──────────────────────────────┘
               ↓
┌─────────────────────────────────────────────┐
│  ApiKeyAuthenticationFilter (@Order(1))     │
│  ✓ Check X-API-KEY header                  │
│  ✓ Validate against master key             │
│  → Pass or Reject (401)                    │
└──────────────┬──────────────────────────────┘
               ↓ (if passed)
┌─────────────────────────────────────────────┐
│  RateLimitFilter (@Order(2))                │
│  ✓ Check rate limit per IP                 │
│  → Pass or Reject (429)                    │
└──────────────┬──────────────────────────────┘
               ↓ (if passed)
┌─────────────────────────────────────────────┐
│  Controller                                 │
│  ✓ Process business logic                  │
│  → Return response                         │
└─────────────────────────────────────────────┘
```

**Why Order Matters:**
- **Order 1 (Auth)**: Check authentication FIRST (don't waste resources if unauthorized)
- **Order 2 (Rate Limit)**: Check rate limit AFTER auth (only count authenticated requests)

---

## Usage Examples

### ✅ **Valid Request (Postman/curl)**

```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "X-API-KEY: k0RIL9mqJAULUYdAS6xPkOwldBcItRMD" \
  -H "Content-Type: application/json" \
  -d '{"user_id": "user123"}'
```

**Postman Setup:**
```
Method: POST
URL: http://localhost:8080/api/v1/sessions
Headers:
  X-API-KEY: k0RIL9mqJAULUYdAS6xPkOwldBcItRMD
  Content-Type: application/json
Body (raw JSON):
  {
    "user_id": "user123"
  }
```

### ❌ **Invalid Requests**

**Missing Header:**
```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "Content-Type: application/json" \
  -d '{"user_id": "user123"}'
# Response: 401 {"error":"Missing X-API-KEY header"}
```

**Wrong API Key:**
```bash
curl -X POST http://localhost:8080/api/v1/sessions \
  -H "X-API-KEY: wrong_key" \
  -H "Content-Type: application/json" \
  -d '{"user_id": "user123"}'
# Response: 401 {"error":"Invalid API key"}
```

---

## Configuration

### Environment Variables (Recommended for Production)

```bash
export API_KEY=your_very_secure_random_key_here
```

### application.properties

```properties
# Direct configuration (less secure)
app.api.key=k0RIL9mqJAULUYdAS6xPkOwldBcItRMD

# Or use environment variable (more secure)
app.api.key=${API_KEY:default_key_for_dev_only}
```

### Docker Compose

```yaml
services:
  app:
    environment:
      - API_KEY=${API_KEY}  # From .env file
```

---

## Logging

The filter logs important events:

```java
log.warn("Missing API key for request: {}", requestPath);
log.warn("Invalid API key for request: {}", requestPath);
log.debug("API key authenticated for request: {}", requestPath);
```

**Example Log Output:**
```
2025-11-22 10:00:00 - Missing API key for request: /api/v1/sessions
2025-11-22 10:00:05 - Invalid API key for request: /api/v1/sessions
2025-11-22 10:00:10 - API key authenticated for request: /api/v1/sessions
```

**Use Cases:**
- **Security Monitoring**: Track failed authentication attempts
- **Debugging**: Identify API integration issues
- **Audit Trail**: Log who is accessing the API

---

## Summary

The `ApiKeyAuthenticationFilter` implements **API key-based authentication** that:

1. **Validates** every request for an `X-API-KEY` header
2. **Compares** the provided key with the master API key
3. **Allows** public endpoints (Swagger, docs) without authentication
4. **Rejects** unauthorized requests with 401 status
5. **Runs first** in the filter chain (before rate limiting)
6. **Logs** authentication attempts for monitoring

It's a **simple, effective** authentication mechanism perfect for API-to-API communication, though for production you might want to enhance it with per-client keys, expiration, and revocation capabilities!

