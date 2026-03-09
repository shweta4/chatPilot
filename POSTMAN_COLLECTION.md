# Postman API Collection for Chat History Service

## Base URL
```
http://localhost:8081/api/v1
```

## Authentication
All requests require the `X-API-KEY` header. The default API key from `.env` is:
```
your_secret_api_key
```

---

## 1. Create Chat Session

### Request
**Method:** `POST`  
**URL:** `http://localhost:8081/api/v1/sessions`  
**Headers:**
```
X-API-KEY: your_secret_api_key
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "user_id": "user123"
}
```

### Response (201 Created)
```json
{
  "sessionId": "123e4567-e89b-12d3-a456-426614174000",
  "userId": "user123",
  "sessionName": "New Chat",
  "createdAt": "2025-11-22T10:00:00",
  "updatedAt": "2025-11-22T10:00:00",
  "isFavorite": false
}
```

---

## 2. Get All Sessions for a User

### Request
**Method:** `GET`  
**URL:** `http://localhost:8081/api/v1/sessions?user_id=user123`  
**Headers:**
```
X-API-KEY: your_secret_api_key
```

### Response (200 OK)
```json
[
  {
    "sessionId": "123e4567-e89b-12d3-a456-426614174000",
    "userId": "user123",
    "sessionName": "New Chat",
    "createdAt": "2025-11-22T10:00:00",
    "updatedAt": "2025-11-22T10:00:00",
    "isFavorite": false
  },
  {
    "sessionId": "223e4567-e89b-12d3-a456-426614174001",
    "userId": "user123",
    "sessionName": "Chat about Java",
    "createdAt": "2025-11-22T09:00:00",
    "updatedAt": "2025-11-22T09:30:00",
    "isFavorite": true
  }
]
```

---

## 3. Create Message in a Session

### Request
**Method:** `POST`  
**URL:** `http://localhost:8081/api/v1/sessions/{session_id}/messages`  
**Replace `{session_id}` with the actual session UUID from step 1**

**Example URL:** `http://localhost:8081/api/v1/sessions/123e4567-e89b-12d3-a456-426614174000/messages`

**Headers:**
```
X-API-KEY: your_secret_api_key
Content-Type: application/json
```

**Body (JSON) - User Message:**
```json
{
  "sender": "USER",
  "content": "Hello, how are you?",
  "retrieved_context": null
}
```

**Body (JSON) - AI Message with RAG Context:**
```json
{
  "sender": "AI",
  "content": "I'm doing well, thank you! How can I help you today?",
  "retrieved_context": {
    "source": "document1.pdf",
    "relevance": 0.95,
    "chunks": [
      {
        "text": "Sample context from document",
        "score": 0.92
      }
    ]
  }
}
```

### Response (201 Created)
```json
{
  "messageId": "323e4567-e89b-12d3-a456-426614174002",
  "sessionId": "123e4567-e89b-12d3-a456-426614174000",
  "sender": "USER",
  "content": "Hello, how are you?",
  "retrievedContext": null,
  "timestamp": "2025-11-22T10:05:00"
}
```

---

## 4. Get Messages from a Session

### Request
**Method:** `GET`  
**URL:** `http://localhost:8081/api/v1/sessions/{session_id}/messages?page=0&size=20`  
**Replace `{session_id}` with the actual session UUID**

**Example URL:** `http://localhost:8081/api/v1/sessions/123e4567-e89b-12d3-a456-426614174000/messages?page=0&size=20`

**Headers:**
```
X-API-KEY: your_secret_api_key
```

**Query Parameters:**
- `page` (optional, default: 0) - Page number (0-indexed)
- `size` (optional, default: 20) - Number of items per page

### Response (200 OK)
```json
{
  "content": [
    {
      "messageId": "323e4567-e89b-12d3-a456-426614174002",
      "sessionId": "123e4567-e89b-12d3-a456-426614174000",
      "sender": "USER",
      "content": "Hello, how are you?",
      "retrievedContext": null,
      "timestamp": "2025-11-22T10:05:00"
    },
    {
      "messageId": "423e4567-e89b-12d3-a456-426614174003",
      "sessionId": "123e4567-e89b-12d3-a456-426614174000",
      "sender": "AI",
      "content": "I'm doing well, thank you!",
      "retrievedContext": {
        "source": "document1.pdf",
        "relevance": 0.95
      },
      "timestamp": "2025-11-22T10:05:30"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": {
      "sorted": false
    }
  },
  "totalElements": 2,
  "totalPages": 1,
  "last": true,
  "size": 20,
  "number": 0,
  "first": true,
  "numberOfElements": 2,
  "empty": false
}
```

---

## 5. Update Session (Rename or Mark as Favorite)

### Request
**Method:** `PATCH`  
**URL:** `http://localhost:8081/api/v1/sessions/{session_id}`  
**Replace `{session_id}` with the actual session UUID**

**Example URL:** `http://localhost:8081/api/v1/sessions/123e4567-e89b-12d3-a456-426614174000`

**Headers:**
```
X-API-KEY: your_secret_api_key
Content-Type: application/json
```

**Body (JSON) - Rename Session:**
```json
{
  "sessionName": "My Important Chat"
}
```

**Body (JSON) - Mark as Favorite:**
```json
{
  "isfavorite": true
}
```

**Body (JSON) - Both:**
```json
{
  "session_name": "My Important Chat",
  "is_favorite": true
}
```

### Response (200 OK)
```json
{
  "sessionId": "123e4567-e89b-12d3-a456-426614174000",
  "userId": "user123",
  "sessionName": "My Important Chat",
  "createdAt": "2025-11-22T10:00:00",
  "updatedAt": "2025-11-22T10:10:00",
  "isFavorite": true
}
```

---

## 6. Delete Session

### Request
**Method:** `DELETE`  
**URL:** `http://localhost:8081/api/v1/sessions/{session_id}`  
**Replace `{session_id}` with the actual session UUID**

**Example URL:** `http://localhost:8081/api/v1/sessions/123e4567-e89b-12d3-a456-426614174000`

**Headers:**
```
X-API-KEY: your_secret_api_key
```

### Response (204 No Content)
No response body.

---

## Complete Workflow Example

1. **Create a session:**
   ```
   POST http://localhost:8081/api/v1/sessions
   Body: { "user_id": "user123" }
   → Save the sessionId from response
   ```

2. **Add a user message:**
   ```
   POST http://localhost:8081/api/v1/sessions/{sessionId}/messages
   Body: { "sender": "USER", "content": "What is Java?" }
   ```

3. **Add an AI response:**
   ```
   POST http://localhost:8081/api/v1/sessions/{sessionId}/messages
   Body: { 
     "sender": "AI", 
     "content": "Java is a programming language...",
     "retrieved_context": { "source": "java-docs.pdf", "relevance": 0.98 }
   }
   ```

4. **Get all messages:**
   ```
   GET http://localhost:8081/api/v1/sessions/{sessionId}/messages
   ```

5. **Rename the session:**
   ```
   PATCH http://localhost:8081/api/v1/sessions/{sessionId}
   Body: { "session_name": "Java Discussion" }
   ```

6. **Get all sessions for user:**
   ```
   GET http://localhost:8081/api/v1/sessions?user_id=user123
   ```

---

## Error Responses

### 401 Unauthorized (Missing/Invalid API Key)
```json
{
  "error": "Invalid API key"
}
```

### 404 Not Found (Session not found)
```json
{
  "timestamp": "2025-11-22T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Session not found: 123e4567-e89b-12d3-a456-426614174000",
  "path": "/api/v1/sessions/123e4567-e89b-12d3-a456-426614174000/messages"
}
```

### 429 Too Many Requests (Rate Limit Exceeded)
```json
{
  "error": "Rate limit exceeded"
}
```

### 400 Bad Request (Validation Error)
```json
{
  "timestamp": "2025-11-22T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: {user_id=user_id is required}",
  "path": "/api/v1/sessions"
}
```

---

## Quick Test in Postman

1. **Create a new Collection** named "Chat History Service"
2. **Set Collection Variables:**
   - `base_url`: `http://localhost:8081/api/v1`
   - `api_key`: `your_secret_api_key`
   - `session_id`: (leave empty, will be set after creating a session)

3. **Create requests with these settings:**

   **Create Session:**
   - Method: POST
   - URL: `{{base_url}}/sessions`
   - Headers: `X-API-KEY: {{api_key}}`
   - Body: `{ "user_id": "user123" }`
   - Tests (to save session_id): 
     ```javascript
     if (pm.response.code === 201) {
         var jsonData = pm.response.json();
         pm.collectionVariables.set("session_id", jsonData.sessionId);
     }
     ```

   **Get Sessions:**
   - Method: GET
   - URL: `{{base_url}}/sessions?user_id=user123`
   - Headers: `X-API-KEY: {{api_key}}`

   **Create Message:**
   - Method: POST
   - URL: `{{base_url}}/sessions/{{session_id}}/messages`
   - Headers: `X-API-KEY: {{api_key}}`
   - Body: `{ "sender": "USER", "content": "Hello!" }`

   **Get Messages:**
   - Method: GET
   - URL: `{{base_url}}/sessions/{{session_id}}/messages?page=0&size=20`
   - Headers: `X-API-KEY: {{api_key}}`

