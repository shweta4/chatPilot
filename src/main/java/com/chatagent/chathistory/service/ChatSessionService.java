package com.chatagent.chathistory.service;

import com.chatagent.chathistory.dto.CreateSessionRequest;
import com.chatagent.chathistory.dto.SessionResponse;
import com.chatagent.chathistory.dto.UpdateSessionRequest;
import com.chatagent.chathistory.entity.ChatSession;
import com.chatagent.chathistory.repository.ChatSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatSessionService {

    private final ChatSessionRepository sessionRepository;

    @Transactional
    public SessionResponse createSession(CreateSessionRequest request) {
        log.info("Creating new session for user: {}", request.getUserId());
        ChatSession session = ChatSession.builder()
                .userId(request.getUserId())
                .sessionName("New Chat")
                .isFavorite(false)
                .build();
        
        ChatSession saved = sessionRepository.save(session);
        log.info("Created session with ID: {}", saved.getSessionId());
        return mapToResponse(saved);
    }

    public List<SessionResponse> getSessionsByUserId(String userId) {
        log.info("Fetching sessions for user: {}", userId);
        List<ChatSession> sessions = sessionRepository.findByUserIdOrderByUpdatedAtDesc(userId);
        return sessions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public SessionResponse updateSession(UUID sessionId, UpdateSessionRequest request) {
        log.info("Updating session: {}", sessionId);
        ChatSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));

        if (request.getSessionName() != null) {
            session.setSessionName(request.getSessionName());
        }
        if (request.getIsFavorite() != null) {
            session.setIsFavorite(request.getIsFavorite());
        }

        ChatSession updated = sessionRepository.save(session);
        log.info("Updated session: {}", sessionId);
        return mapToResponse(updated);
    }

    @Transactional
    public void deleteSession(UUID sessionId) {
        log.info("Deleting session: {}", sessionId);
        if (!sessionRepository.existsById(sessionId)) {
            throw new RuntimeException("Session not found: " + sessionId);
        }
        sessionRepository.deleteById(sessionId);
        log.info("Deleted session: {}", sessionId);
    }

    public ChatSession getSessionById(UUID sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Session not found: " + sessionId));
    }

    private SessionResponse mapToResponse(ChatSession session) {
        return SessionResponse.builder()
                .sessionId(session.getSessionId())
                .userId(session.getUserId())
                .sessionName(session.getSessionName())
                .createdAt(session.getCreatedAt())
                .updatedAt(session.getUpdatedAt())
                .isFavorite(session.getIsFavorite())
                .build();
    }
}

