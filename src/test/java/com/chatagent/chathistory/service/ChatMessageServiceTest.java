package com.chatagent.chathistory.service;

import com.chatagent.chathistory.dto.CreateMessageRequest;
import com.chatagent.chathistory.dto.MessageResponse;
import com.chatagent.chathistory.entity.ChatMessage;
import com.chatagent.chathistory.entity.ChatSession;
import com.chatagent.chathistory.repository.ChatMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChatMessageService Tests")
class ChatMessageServiceTest {

    @Mock
    private ChatMessageRepository messageRepository;

    @Mock
    private ChatSessionService sessionService;

    @InjectMocks
    private ChatMessageService chatMessageService;

    private UUID sessionId;
    private UUID messageId;
    private ChatSession mockSession;
    private ChatMessage mockMessage;
    private LocalDateTime testDateTime;

    @BeforeEach
    void setUp() {
        sessionId = UUID.randomUUID();
        messageId = UUID.randomUUID();
        testDateTime = LocalDateTime.now();

        mockSession = ChatSession.builder()
                .sessionId(sessionId)
                .userId("user123")
                .sessionName("Test Chat")
                .isFavorite(false)
                .createdAt(testDateTime)
                .updatedAt(testDateTime)
                .build();

        mockMessage = ChatMessage.builder()
                .messageId(messageId)
                .session(mockSession)
                .sender("USER")
                .content("Hello, how are you?")
                .retrievedContext(null)
                .timestamp(testDateTime)
                .build();
    }

    @Test
    @DisplayName("Should create message successfully")
    void testCreateMessage_Success() {
        // Given
        CreateMessageRequest request = new CreateMessageRequest();
        request.setSender("USER");
        request.setContent("Hello, how are you?");
        request.setRetrievedContext(null);

        when(sessionService.getSessionById(sessionId)).thenReturn(mockSession);
        when(messageRepository.save(any(ChatMessage.class))).thenReturn(mockMessage);

        // When
        MessageResponse response = chatMessageService.createMessage(sessionId, request);

        // Then
        assertNotNull(response);
        assertEquals(messageId, response.getMessageId());
        assertEquals(sessionId, response.getSessionId());
        assertEquals("USER", response.getSender());
        assertEquals("Hello, how are you?", response.getContent());
        assertNull(response.getRetrievedContext());
        assertNotNull(response.getTimestamp());

        verify(sessionService, times(1)).getSessionById(sessionId);
        verify(messageRepository, times(1)).save(any(ChatMessage.class));
    }

    @Test
    @DisplayName("Should create message with RAG context successfully")
    void testCreateMessage_WithRetrievedContext() {
        // Given
        CreateMessageRequest request = new CreateMessageRequest();
        request.setSender("AI");
        request.setContent("I'm doing well, thank you!");
        
        Map<String, Object> context = new HashMap<>();
        context.put("source", "document1.pdf");
        context.put("relevance", 0.95);
        context.put("chunks", Arrays.asList("chunk1", "chunk2"));
        request.setRetrievedContext(context);

        ChatMessage messageWithContext = ChatMessage.builder()
                .messageId(messageId)
                .session(mockSession)
                .sender("AI")
                .content("I'm doing well, thank you!")
                .retrievedContext(context)
                .timestamp(testDateTime)
                .build();

        when(sessionService.getSessionById(sessionId)).thenReturn(mockSession);
        when(messageRepository.save(any(ChatMessage.class))).thenReturn(messageWithContext);

        // When
        MessageResponse response = chatMessageService.createMessage(sessionId, request);

        // Then
        assertNotNull(response);
        assertEquals("AI", response.getSender());
        assertNotNull(response.getRetrievedContext());
        assertEquals("document1.pdf", response.getRetrievedContext().get("source"));
        assertEquals(0.95, response.getRetrievedContext().get("relevance"));

        verify(sessionService, times(1)).getSessionById(sessionId);
        verify(messageRepository, times(1)).save(any(ChatMessage.class));
    }

    @Test
    @DisplayName("Should throw exception when creating message for non-existent session")
    void testCreateMessage_SessionNotFound() {
        // Given
        CreateMessageRequest request = new CreateMessageRequest();
        request.setSender("USER");
        request.setContent("Hello");

        when(sessionService.getSessionById(sessionId))
                .thenThrow(new RuntimeException("Session not found: " + sessionId));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            chatMessageService.createMessage(sessionId, request);
        });

        assertEquals("Session not found: " + sessionId, exception.getMessage());
        verify(sessionService, times(1)).getSessionById(sessionId);
        verify(messageRepository, never()).save(any(ChatMessage.class));
    }

    @Test
    @DisplayName("Should get messages by session ID successfully")
    void testGetMessagesBySessionId_Success() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        
        ChatMessage message1 = ChatMessage.builder()
                .messageId(UUID.randomUUID())
                .session(mockSession)
                .sender("USER")
                .content("Hello")
                .retrievedContext(null)
                .timestamp(testDateTime)
                .build();

        ChatMessage message2 = ChatMessage.builder()
                .messageId(UUID.randomUUID())
                .session(mockSession)
                .sender("AI")
                .content("Hi there!")
                .retrievedContext(null)
                .timestamp(testDateTime.plusSeconds(30))
                .build();

        List<ChatMessage> messages = Arrays.asList(message1, message2);
        Page<ChatMessage> messagePage = new PageImpl<>(messages, pageable, 2);

        when(sessionService.getSessionById(sessionId)).thenReturn(mockSession);
        when(messageRepository.findBySession_SessionIdOrderByTimestampAsc(eq(sessionId), eq(pageable)))
                .thenReturn(messagePage);

        // When
        Page<MessageResponse> responsePage = chatMessageService.getMessagesBySessionId(sessionId, pageable);

        // Then
        assertNotNull(responsePage);
        assertEquals(2, responsePage.getTotalElements());
        assertEquals(2, responsePage.getContent().size());
        assertEquals("USER", responsePage.getContent().get(0).getSender());
        assertEquals("AI", responsePage.getContent().get(1).getSender());

        verify(sessionService, times(1)).getSessionById(sessionId);
        verify(messageRepository, times(1))
                .findBySession_SessionIdOrderByTimestampAsc(eq(sessionId), eq(pageable));
    }

    @Test
    @DisplayName("Should return empty page when session has no messages")
    void testGetMessagesBySessionId_EmptyPage() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<ChatMessage> emptyPage = new PageImpl<>(Collections.emptyList(), pageable, 0);

        when(sessionService.getSessionById(sessionId)).thenReturn(mockSession);
        when(messageRepository.findBySession_SessionIdOrderByTimestampAsc(eq(sessionId), eq(pageable)))
                .thenReturn(emptyPage);

        // When
        Page<MessageResponse> responsePage = chatMessageService.getMessagesBySessionId(sessionId, pageable);

        // Then
        assertNotNull(responsePage);
        assertEquals(0, responsePage.getTotalElements());
        assertTrue(responsePage.getContent().isEmpty());

        verify(sessionService, times(1)).getSessionById(sessionId);
        verify(messageRepository, times(1))
                .findBySession_SessionIdOrderByTimestampAsc(eq(sessionId), eq(pageable));
    }

    @Test
    @DisplayName("Should handle pagination correctly")
    void testGetMessagesBySessionId_WithPagination() {
        // Given
        Pageable pageable = PageRequest.of(1, 10); // Second page, 10 items per page
        
        List<ChatMessage> messages = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            messages.add(ChatMessage.builder()
                    .messageId(UUID.randomUUID())
                    .session(mockSession)
                    .sender(i % 2 == 0 ? "USER" : "AI")
                    .content("Message " + i)
                    .timestamp(testDateTime.plusSeconds(i))
                    .build());
        }
        
        Page<ChatMessage> messagePage = new PageImpl<>(messages, pageable, 25); // Total 25 messages

        when(sessionService.getSessionById(sessionId)).thenReturn(mockSession);
        when(messageRepository.findBySession_SessionIdOrderByTimestampAsc(eq(sessionId), eq(pageable)))
                .thenReturn(messagePage);

        // When
        Page<MessageResponse> responsePage = chatMessageService.getMessagesBySessionId(sessionId, pageable);

        // Then
        assertNotNull(responsePage);
        assertEquals(25, responsePage.getTotalElements());
        assertEquals(10, responsePage.getContent().size());
        assertEquals(1, responsePage.getNumber()); // Second page (0-indexed)

        verify(sessionService, times(1)).getSessionById(sessionId);
        verify(messageRepository, times(1))
                .findBySession_SessionIdOrderByTimestampAsc(eq(sessionId), eq(pageable));
    }

    @Test
    @DisplayName("Should throw exception when getting messages for non-existent session")
    void testGetMessagesBySessionId_SessionNotFound() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);

        when(sessionService.getSessionById(sessionId))
                .thenThrow(new RuntimeException("Session not found: " + sessionId));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            chatMessageService.getMessagesBySessionId(sessionId, pageable);
        });

        assertEquals("Session not found: " + sessionId, exception.getMessage());
        verify(sessionService, times(1)).getSessionById(sessionId);
        verify(messageRepository, never())
                .findBySession_SessionIdOrderByTimestampAsc(any(), any());
    }

    @Test
    @DisplayName("Should create message with different sender types")
    void testCreateMessage_DifferentSenderTypes() {
        // Given - Test USER sender
        CreateMessageRequest userRequest = new CreateMessageRequest();
        userRequest.setSender("USER");
        userRequest.setContent("User message");

        ChatMessage userMessage = ChatMessage.builder()
                .messageId(UUID.randomUUID())
                .session(mockSession)
                .sender("USER")
                .content("User message")
                .timestamp(testDateTime)
                .build();

        when(sessionService.getSessionById(sessionId)).thenReturn(mockSession);
        when(messageRepository.save(any(ChatMessage.class))).thenReturn(userMessage);

        // When
        MessageResponse userResponse = chatMessageService.createMessage(sessionId, userRequest);

        // Then
        assertEquals("USER", userResponse.getSender());

        // Given - Test AI sender
        CreateMessageRequest aiRequest = new CreateMessageRequest();
        aiRequest.setSender("AI");
        aiRequest.setContent("AI message");

        ChatMessage aiMessage = ChatMessage.builder()
                .messageId(UUID.randomUUID())
                .session(mockSession)
                .sender("AI")
                .content("AI message")
                .timestamp(testDateTime)
                .build();

        when(messageRepository.save(any(ChatMessage.class))).thenReturn(aiMessage);

        // When
        MessageResponse aiResponse = chatMessageService.createMessage(sessionId, aiRequest);

        // Then
        assertEquals("AI", aiResponse.getSender());
    }
}

