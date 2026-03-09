package com.chatagent.chathistory.service;

import com.chatagent.chathistory.dto.CreateMessageRequest;
import com.chatagent.chathistory.dto.MessageResponse;
import com.chatagent.chathistory.entity.ChatMessage;
import com.chatagent.chathistory.entity.ChatSession;
import com.chatagent.chathistory.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatMessageService {

    private final ChatMessageRepository messageRepository;
    private final ChatSessionService sessionService;

    @Transactional
    public MessageResponse createMessage(UUID sessionId, CreateMessageRequest request) {
        log.info("Creating message for session: {}", sessionId);
        ChatSession session = sessionService.getSessionById(sessionId);
        
        ChatMessage message = ChatMessage.builder()
                .session(session)
                .sender(request.getSender())
                .content(request.getContent())
                .retrievedContext(request.getRetrievedContext())
                .build();
        
        ChatMessage saved = messageRepository.save(message);
        log.info("Created message with ID: {}", saved.getMessageId());
        return mapToResponse(saved);
    }

    public Page<MessageResponse> getMessagesBySessionId(UUID sessionId, Pageable pageable) {
        log.info("Fetching messages for session: {} with page: {}, size: {}", 
                sessionId, pageable.getPageNumber(), pageable.getPageSize());
        
        // Verify session exists
        sessionService.getSessionById(sessionId);
        
        Page<ChatMessage> messages = messageRepository.findBySession_SessionIdOrderByTimestampAsc(sessionId, pageable);
        return messages.map(this::mapToResponse);
    }

    private MessageResponse mapToResponse(ChatMessage message) {
        return MessageResponse.builder()
                .messageId(message.getMessageId())
                .sessionId(message.getSession().getSessionId())
                .sender(message.getSender())
                .content(message.getContent())
                .retrievedContext(message.getRetrievedContext())
                .timestamp(message.getTimestamp())
                .build();
    }
}

