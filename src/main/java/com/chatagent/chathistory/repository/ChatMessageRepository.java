package com.chatagent.chathistory.repository;

import com.chatagent.chathistory.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    Page<ChatMessage> findBySession_SessionIdOrderByTimestampAsc(UUID sessionId, Pageable pageable);
}

