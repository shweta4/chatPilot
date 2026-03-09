# RateLimitFilter.java - Detailed Explanation

## Overview

The `RateLimitFilter` is a **Spring Boot filter** that implements **rate limiting** using the **Token Bucket Algorithm** via the Bucket4j library. It prevents API abuse by limiting the number of requests per IP address within a specific time window.

---

## How It Works - Step by Step

### 1. **Filter Registration & Order**

```java
@Component
@Order(2)
public class RateLimitFilter extends OncePerRequestFilter
```

- **`@Component`**: Makes it a Spring-managed bean, automatically registered in the filter chain
- **`@Order(2)`**: Executes **after** the API key authentication filter (which has `@Order(1)`)
- **`OncePerRequestFilter`**: Ensures the filter runs exactly once per HTTP request

**Filter Execution Order:**
1. API Key Authentication Filter (`@Order(1)`) - Checks API key first
2. **Rate Limit Filter (`@Order(2)`)** - Then checks rate limits
3. Controller/Handler - Finally processes the request

---

### 2. **Token Bucket Algorithm**

The filter uses a **Token Bucket** algorithm, which works like this:

```
┌─────────────────────────────────────┐
│   Token Bucket (Capacity: 100)     │
│                                     │
│   [●][●][●][●][●]...[●] (100 tokens)│
│                                     │
│   Each request consumes 1 token    │
│   Tokens refill over time           │
└─────────────────────────────────────┘
```

**How it works:**
- **Bucket Capacity**: Maximum number of tokens (default: 100)
- **Token Consumption**: Each request consumes 1 token
- **Token Refill**: Tokens are refilled continuously at a fixed rate
- **If bucket is empty**: Request is rejected (429 Too Many Requests)

**Example:**
- Capacity: 100 tokens
- Refill: 100 tokens per minute
- If you make 50 requests in 30 seconds → 50 tokens consumed, 50 remaining
- After 1 minute → bucket refills to 100 tokens

---

### 3. **Per-IP Rate Limiting**

```java
private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
```

- **Separate bucket per IP**: Each client IP address gets its own token bucket
- **Thread-safe storage**: `ConcurrentHashMap` allows concurrent access from multiple threads
- **Memory efficient**: Buckets are created on-demand when a new IP makes a request

**Example:**
```
IP: 192.168.1.1 → Bucket with 100 tokens
IP: 192.168.1.2 → Separate bucket with 100 tokens
IP: 10.0.0.1    → Another separate bucket with 100 tokens
```

Each IP is rate-limited independently!

---

### 4. **Request Processing Flow**

```java
protected void doFilterInternal(HttpServletRequest request, 
                                HttpServletResponse response, 
                                FilterChain filterChain) {
    
    // Step 1: Extract client IP
    String clientIp = getClientIp(request);
    
    // Step 2: Get or create bucket for this IP
    Bucket bucket = buckets.computeIfAbsent(clientIp, this::createBucket);
    
    // Step 3: Try to consume 1 token
    if (bucket.tryConsume(1)) {
        // ✅ Token available → Allow request
        filterChain.doFilter(request, response);
    } else {
        // ❌ No tokens → Reject request
        response.setStatus(429);
        response.getWriter().write("{\"error\":\"Rate limit exceeded\"}");
    }
}
```

**Flow Diagram:**
```
Request arrives
    ↓
Extract IP address
    ↓
Get/Create bucket for IP
    ↓
Try to consume 1 token
    ↓
    ├─→ Token available? ──YES──→ Allow request ──→ Continue to controller
    │
    └─→ Token available? ──NO───→ Reject (429) ──→ Return error
```

---

### 5. **IP Address Detection**

```java
private String getClientIp(HttpServletRequest request) {
    // 1. Check X-Forwarded-For header (for proxies/load balancers)
    String xForwardedFor = request.getHeader("X-Forwarded-For");
    if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
        return xForwardedFor.split(",")[0].trim(); // First IP in chain
    }
    
    // 2. Check X-Real-IP header (alternative proxy header)
    String xRealIp = request.getHeader("X-Real-IP");
    if (xRealIp != null && !xRealIp.isEmpty()) {
        return xRealIp;
    }
    
    // 3. Fallback to direct connection IP
    return request.getRemoteAddr();
}
```

**Why this matters:**
- **Behind proxy/load balancer**: Real client IP is in headers
- **Direct connection**: Use `getRemoteAddr()`
- **X-Forwarded-For**: Can contain multiple IPs (client → proxy1 → proxy2), so we take the first one

**Example:**
```
X-Forwarded-For: 203.0.113.1, 198.51.100.1
→ Returns: 203.0.113.1 (the original client IP)
```

---

### 6. **Bucket Configuration**

```java
private Bucket createBucket(String key) {
    Bandwidth limit = Bandwidth.builder()
        .capacity(capacity)                    // Max tokens: 100
        .refillGreedy(capacity, Duration.ofMinutes(refillMinutes))  // Refill: 100/min
        .build();
    return Bucket.builder().addLimit(limit).build();
}
```

**Configuration Parameters:**
- **`capacity`**: Maximum tokens in bucket (default: 100)
- **`refillGreedy`**: Refill strategy
  - **Greedy refill**: Tokens are added continuously over time
  - **Refill rate**: `capacity` tokens per `refillMinutes` minutes
  - Example: 100 tokens per 1 minute = ~1.67 tokens per second

**Refill Strategies:**
- **`refillGreedy`**: Tokens refill continuously (smooth rate)
- **`refillIntervally`**: Tokens refill in bursts at intervals

**Example Timeline:**
```
Time 0:00 → Bucket: [100 tokens]
Time 0:30 → 50 requests → Bucket: [50 tokens]
Time 1:00 → Refill complete → Bucket: [100 tokens] (refilled)
```

---

### 7. **Configuration from Properties**

```java
@Value("${app.rate-limit.capacity:100}")
private int capacity;

@Value("${app.rate-limit.refill-minutes:1}")
private int refillMinutes;
```

**From `application.properties`:**
```properties
app.rate-limit.capacity=100
app.rate-limit.refill-minutes=1
```

**What this means:**
- **100 requests per minute** per IP address
- Can be changed via environment variables:
  ```bash
  RATE_LIMIT_CAPACITY=200
  RATE_LIMIT_REFILL_MINUTES=1
  # = 200 requests per minute
  ```

---

## Real-World Example

### Scenario: Client makes multiple requests

**Initial State:**
```
IP: 192.168.1.100
Bucket: [100 tokens available]
```

**Request 1:**
```
POST /api/v1/sessions
→ tryConsume(1) → ✅ Success (99 tokens left)
→ Request allowed
```

**Request 2-50:**
```
→ All succeed (50 tokens left)
```

**Request 51-100:**
```
→ All succeed (0 tokens left)
```

**Request 101 (within same minute):**
```
→ tryConsume(1) → ❌ Failed (0 tokens)
→ HTTP 429 Too Many Requests
→ Response: {"error":"Rate limit exceeded"}
```

**After 1 minute:**
```
→ Bucket refills to 100 tokens
→ Requests can proceed again
```

---

## Key Features

### ✅ **Advantages:**

1. **Per-IP Isolation**: Each IP has its own bucket (fair distribution)
2. **Thread-Safe**: Uses `ConcurrentHashMap` for concurrent access
3. **Memory Efficient**: Buckets created on-demand
4. **Configurable**: Easy to adjust via properties
5. **Smooth Rate Limiting**: Greedy refill provides continuous token availability
6. **Early Rejection**: Blocks requests before they reach controllers (saves resources)

### ⚠️ **Considerations:**

1. **Memory Growth**: Each unique IP creates a bucket (can grow with many clients)
2. **No Persistence**: Buckets are in-memory (lost on restart)
3. **Distributed Systems**: Won't work across multiple server instances (needs Redis for distributed rate limiting)

---

## Comparison: Greedy vs Interval Refill

### **Greedy Refill** (Current Implementation)
```
Time: 0:00 → 100 tokens
Time: 0:30 → 50 tokens (50 requests made, 50 tokens refilled)
Time: 1:00 → 100 tokens (fully refilled)
```
- **Smooth**: Tokens refill continuously
- **Better UX**: Users can make requests throughout the time window

### **Interval Refill** (Alternative)
```
Time: 0:00 → 100 tokens
Time: 0:30 → 50 tokens (50 requests made, 0 tokens refilled)
Time: 1:00 → 100 tokens (all refilled at once)
```
- **Bursty**: All tokens refill at once
- **Can cause thundering herd**: Many requests right after refill

---

## Integration with Spring Boot

### Filter Chain Execution:
```
HTTP Request
    ↓
[API Key Filter] (@Order(1)) → Validates API key
    ↓
[Rate Limit Filter] (@Order(2)) → Checks rate limit ← YOU ARE HERE
    ↓
[Controller] → Processes business logic
    ↓
HTTP Response
```

### If Rate Limit Exceeded:
```
HTTP Request
    ↓
[API Key Filter] → ✅ Passed
    ↓
[Rate Limit Filter] → ❌ Blocked (429 response sent)
    ↓
[Controller] → Never reached
    ↓
HTTP 429 Response
```

---

## Testing Rate Limiting

### Test in Postman:

1. **Create a Collection** with multiple requests
2. **Use Collection Runner** to send 101 requests rapidly
3. **Observe**: First 100 succeed, 101st returns 429

### Test with cURL:
```bash
# Send 101 requests
for i in {1..101}; do
  curl -H "X-API-KEY: your_secret_api_key" \
       http://localhost:8080/api/v1/sessions?user_id=test
  echo "Request $i"
done
```

### Expected Result:
```
Request 1-100: HTTP 200 OK
Request 101: HTTP 429 Too Many Requests
{"error":"Rate limit exceeded"}
```

---

## Summary

The `RateLimitFilter` implements a **per-IP rate limiting** mechanism using:

1. **Token Bucket Algorithm** (via Bucket4j)
2. **Per-IP Buckets** (stored in ConcurrentHashMap)
3. **Greedy Refill Strategy** (smooth token replenishment)
4. **Configurable Limits** (100 requests/minute by default)
5. **Early Rejection** (blocks before reaching controllers)

It protects your API from abuse while allowing legitimate users to make requests within the configured limits!

