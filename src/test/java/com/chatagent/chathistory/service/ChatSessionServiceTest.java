package com.chatagent.chathistory.service;

import com.chatagent.chathistory.dto.CreateSessionRequest;
import com.chatagent.chathistory.dto.SessionResponse;
import com.chatagent.chathistory.dto.UpdateSessionRequest;
import com.chatagent.chathistory.entity.ChatSession;
import com.chatagent.chathistory.repository.ChatSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChatSessionService Tests")
class ChatSessionServiceTest {

    @Mock
    private ChatSessionRepository sessionRepository;

    @InjectMocks
    private ChatSessionService chatSessionService;

    private UUID sessionId;
    private String userId;
    private ChatSession mockSession;
    private LocalDateTime testDateTime;

    @BeforeEach
    void setUp() {
        sessionId = UUID.randomUUID();
        userId = "user123";
        testDateTime = LocalDateTime.now();
        
        mockSession = ChatSession.builder()
                .sessionId(sessionId)
                .userId(userId)
                .sessionName("New Chat")
                .isFavorite(false)
                .createdAt(testDateTime)
                .updatedAt(testDateTime)
                .build();
    }

    @Test
    @DisplayName("Should create session successfully")
    void testCreateSession_Success() {
        // Given
        CreateSessionRequest request = new CreateSessionRequest();
        request.setUserId(userId);

        ChatSession savedSession = ChatSession.builder()
                .sessionId(sessionId)
                .userId(userId)
                .sessionName("New Chat")
                .isFavorite(false)
                .createdAt(testDateTime)
                .updatedAt(testDateTime)
                .build();

        when(sessionRepository.save(any(ChatSession.class))).thenReturn(savedSession);

        // When
        SessionResponse response = chatSessionService.createSession(request);

        // Then
        assertNotNull(response);
        assertEquals(sessionId, response.getSessionId());
        assertEquals(userId, response.getUserId());
        assertEquals("New Chat", response.getSessionName());
        assertFalse(response.getIsFavorite());
        assertNotNull(response.getCreatedAt());
        assertNotNull(response.getUpdatedAt());

        verify(sessionRepository, times(1)).save(any(ChatSession.class));
    }

    @Test
    @DisplayName("Should get sessions by user ID successfully")
    void testGetSessionsByUserId_Success() {
        // Given
        ChatSession session1 = ChatSession.builder()
                .sessionId(sessionId)
                .userId(userId)
                .sessionName("Session 1")
                .isFavorite(false)
                .createdAt(testDateTime)
                .updatedAt(testDateTime)
                .build();

        UUID sessionId2 = UUID.randomUUID();
        ChatSession session2 = ChatSession.builder()
                .sessionId(sessionId2)
                .userId(userId)
                .sessionName("Session 2")
                .isFavorite(true)
                .createdAt(testDateTime.minusHours(1))
                .updatedAt(testDateTime.minusMinutes(30))
                .build();

        List<ChatSession> sessions = Arrays.asList(session1, session2);
        when(sessionRepository.findByUserIdOrderByUpdatedAtDesc(userId)).thenReturn(sessions);

        // When
        List<SessionResponse> responses = chatSessionService.getSessionsByUserId(userId);

        // Then
        assertNotNull(responses);
        assertEquals(2, responses.size());
        assertEquals(sessionId, responses.get(0).getSessionId());
        assertEquals(sessionId2, responses.get(1).getSessionId());

        verify(sessionRepository, times(1)).findByUserIdOrderByUpdatedAtDesc(userId);
    }

    @Test
    @DisplayName("Should return empty list when user has no sessions")
    void testGetSessionsByUserId_EmptyList() {
        // Given
        when(sessionRepository.findByUserIdOrderByUpdatedAtDesc(userId)).thenReturn(Arrays.asList());

        // When
        List<SessionResponse> responses = chatSessionService.getSessionsByUserId(userId);

        // Then
        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(sessionRepository, times(1)).findByUserIdOrderByUpdatedAtDesc(userId);
    }

    @Test
    @DisplayName("Should update session name successfully")
    void testUpdateSession_UpdateSessionName() {
        // Given
        String newSessionName = "Updated Chat Name";
        UpdateSessionRequest request = new UpdateSessionRequest();
        request.setSessionName(newSessionName);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(mockSession));
        when(sessionRepository.save(any(ChatSession.class))).thenReturn(mockSession);

        // When
        SessionResponse response = chatSessionService.updateSession(sessionId, request);

        // Then
        assertNotNull(response);
        verify(sessionRepository, times(1)).findById(sessionId);
        verify(sessionRepository, times(1)).save(mockSession);
        assertEquals(newSessionName, mockSession.getSessionName());
    }

    @Test
    @DisplayName("Should update isFavorite flag successfully")
    void testUpdateSession_UpdateIsFavorite() {
        // Given
        UpdateSessionRequest request = new UpdateSessionRequest();
        request.setIsFavorite(true);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(mockSession));
        when(sessionRepository.save(any(ChatSession.class))).thenReturn(mockSession);

        // When
        SessionResponse response = chatSessionService.updateSession(sessionId, request);

        // Then
        assertNotNull(response);
        verify(sessionRepository, times(1)).findById(sessionId);
        verify(sessionRepository, times(1)).save(mockSession);
        assertTrue(mockSession.getIsFavorite());
    }

    @Test
    @DisplayName("Should update both session name and isFavorite")
    void testUpdateSession_UpdateBothFields() {
        // Given
        String newSessionName = "Important Chat";
        UpdateSessionRequest request = new UpdateSessionRequest();
        request.setSessionName(newSessionName);
        request.setIsFavorite(true);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(mockSession));
        when(sessionRepository.save(any(ChatSession.class))).thenReturn(mockSession);

        // When
        SessionResponse response = chatSessionService.updateSession(sessionId, request);

        // Then
        assertNotNull(response);
        verify(sessionRepository, times(1)).findById(sessionId);
        verify(sessionRepository, times(1)).save(mockSession);
        assertEquals(newSessionName, mockSession.getSessionName());
        assertTrue(mockSession.getIsFavorite());
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent session")
    void testUpdateSession_SessionNotFound() {
        // Given
        UpdateSessionRequest request = new UpdateSessionRequest();
        request.setSessionName("New Name");

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            chatSessionService.updateSession(sessionId, request);
        });

        assertEquals("Session not found: " + sessionId, exception.getMessage());
        verify(sessionRepository, times(1)).findById(sessionId);
        verify(sessionRepository, never()).save(any(ChatSession.class));
    }

    @Test
    @DisplayName("Should delete session successfully")
    void testDeleteSession_Success() {
        // Given
        when(sessionRepository.existsById(sessionId)).thenReturn(true);
        doNothing().when(sessionRepository).deleteById(sessionId);

        // When
        chatSessionService.deleteSession(sessionId);

        // Then
        verify(sessionRepository, times(1)).existsById(sessionId);
        verify(sessionRepository, times(1)).deleteById(sessionId);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent session")
    void testDeleteSession_SessionNotFound() {
        // Given
        when(sessionRepository.existsById(sessionId)).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            chatSessionService.deleteSession(sessionId);
        });

        assertEquals("Session not found: " + sessionId, exception.getMessage());
        verify(sessionRepository, times(1)).existsById(sessionId);
        verify(sessionRepository, never()).deleteById(sessionId);
    }

    @Test
    @DisplayName("Should get session by ID successfully")
    void testGetSessionById_Success() {
        // Given
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(mockSession));

        // When
        ChatSession result = chatSessionService.getSessionById(sessionId);

        // Then
        assertNotNull(result);
        assertEquals(sessionId, result.getSessionId());
        assertEquals(userId, result.getUserId());
        verify(sessionRepository, times(1)).findById(sessionId);
    }

    @Test
    @DisplayName("Should throw exception when getting non-existent session")
    void testGetSessionById_SessionNotFound() {
        // Given
        when(sessionRepository.findById(sessionId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            chatSessionService.getSessionById(sessionId);
        });

        assertEquals("Session not found: " + sessionId, exception.getMessage());
        verify(sessionRepository, times(1)).findById(sessionId);
    }

    @Test
    @DisplayName("Should handle null session name in update request")
    void testUpdateSession_NullSessionName() {
        // Given
        UpdateSessionRequest request = new UpdateSessionRequest();
        request.setSessionName(null);
        request.setIsFavorite(true);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(mockSession));
        when(sessionRepository.save(any(ChatSession.class))).thenReturn(mockSession);

        // When
        SessionResponse response = chatSessionService.updateSession(sessionId, request);

        // Then
        assertNotNull(response);
        // Session name should remain unchanged
        assertEquals("New Chat", mockSession.getSessionName());
        assertTrue(mockSession.getIsFavorite());
    }

    @Test
    @DisplayName("Should handle null isFavorite in update request")
    void testUpdateSession_NullIsFavorite() {
        // Given
        UpdateSessionRequest request = new UpdateSessionRequest();
        request.setSessionName("Updated Name");
        request.setIsFavorite(null);

        when(sessionRepository.findById(sessionId)).thenReturn(Optional.of(mockSession));
        when(sessionRepository.save(any(ChatSession.class))).thenReturn(mockSession);

        // When
        SessionResponse response = chatSessionService.updateSession(sessionId, request);

        // Then
        assertNotNull(response);
        assertEquals("Updated Name", mockSession.getSessionName());
        // isFavorite should remain unchanged
        assertFalse(mockSession.getIsFavorite());
    }
}

