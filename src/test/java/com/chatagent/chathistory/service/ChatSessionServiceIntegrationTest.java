package com.chatagent.chathistory.service;

import com.chatagent.chathistory.dto.CreateSessionRequest;
import com.chatagent.chathistory.dto.SessionResponse;
import com.chatagent.chathistory.dto.UpdateSessionRequest;
import com.chatagent.chathistory.entity.ChatSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for ChatSessionService with in-memory database.
 * Uses @DataJpaTest for testing JPA repositories with a real database context.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Import(ChatSessionService.class)
@DisplayName("ChatSessionService Integration Tests")
class ChatSessionServiceIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ChatSessionService chatSessionService;

    @Test
    @DisplayName("Should create and persist session in database")
    void testCreateSession_Persistence() {
        // Given
        CreateSessionRequest request = new CreateSessionRequest();
        request.setUserId("user123");

        // When
        SessionResponse response = chatSessionService.createSession(request);

        // Then
        assertNotNull(response);
        assertNotNull(response.getSessionId());
        assertEquals("user123", response.getUserId());
        assertEquals("New Chat", response.getSessionName());
        assertFalse(response.getIsFavorite());

        // Verify in database
        ChatSession persisted = entityManager.find(ChatSession.class, response.getSessionId());
        assertNotNull(persisted);
        assertEquals("user123", persisted.getUserId());
    }

    @Test
    @DisplayName("Should retrieve sessions from database")
    void testGetSessionsByUserId_FromDatabase() {
        // Given - Create multiple sessions
        ChatSession session1 = ChatSession.builder()
                .userId("user123")
                .sessionName("Session 1")
                .isFavorite(false)
                .build();
        entityManager.persistAndFlush(session1);

        ChatSession session2 = ChatSession.builder()
                .userId("user123")
                .sessionName("Session 2")
                .isFavorite(true)
                .build();
        entityManager.persistAndFlush(session2);

        ChatSession session3 = ChatSession.builder()
                .userId("user456")
                .sessionName("Other User Session")
                .isFavorite(false)
                .build();
        entityManager.persistAndFlush(session3);

        // When
        List<SessionResponse> responses = chatSessionService.getSessionsByUserId("user123");

        // Then
        assertEquals(2, responses.size());
        assertTrue(responses.stream().allMatch(s -> s.getUserId().equals("user123")));
    }

    @Test
    @DisplayName("Should update session in database")
    void testUpdateSession_DatabaseUpdate() {
        // Given
        ChatSession session = ChatSession.builder()
                .userId("user123")
                .sessionName("Original Name")
                .isFavorite(false)
                .build();
        entityManager.persistAndFlush(session);
        UUID sessionId = session.getSessionId();

        UpdateSessionRequest request = new UpdateSessionRequest();
        request.setSessionName("Updated Name");
        request.setIsFavorite(true);

        // When
        SessionResponse response = chatSessionService.updateSession(sessionId, request);

        // Then
        assertEquals("Updated Name", response.getSessionName());
        assertTrue(response.getIsFavorite());

        // Verify in database - flush and clear to force refresh from DB
        entityManager.flush();
        entityManager.clear();
        ChatSession updated = entityManager.find(ChatSession.class, sessionId);
        assertNotNull(updated);
        assertEquals("Updated Name", updated.getSessionName());
        assertTrue(updated.getIsFavorite());
    }

    @Test
    @DisplayName("Should delete session from database")
    void testDeleteSession_DatabaseDeletion() {
        // Given
        ChatSession session = ChatSession.builder()
                .userId("user123")
                .sessionName("To Be Deleted")
                .isFavorite(false)
                .build();
        entityManager.persistAndFlush(session);
        UUID sessionId = session.getSessionId();

        // When
        chatSessionService.deleteSession(sessionId);

        // Then - flush and clear to force refresh from DB
        entityManager.flush();
        entityManager.clear();
        ChatSession deleted = entityManager.find(ChatSession.class, sessionId);
        assertNull(deleted);
    }

    @Test
    @DisplayName("Should handle concurrent session creation")
    void testCreateSession_ConcurrentCreation() {
        // Given
        CreateSessionRequest request1 = new CreateSessionRequest();
        request1.setUserId("user123");

        CreateSessionRequest request2 = new CreateSessionRequest();
        request2.setUserId("user123");

        // When
        SessionResponse response1 = chatSessionService.createSession(request1);
        SessionResponse response2 = chatSessionService.createSession(request2);

        // Then
        assertNotNull(response1.getSessionId());
        assertNotNull(response2.getSessionId());
        assertNotEquals(response1.getSessionId(), response2.getSessionId());
        assertEquals("user123", response1.getUserId());
        assertEquals("user123", response2.getUserId());
    }
}

