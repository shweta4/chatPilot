package com.chatagent.chathistory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageResponse {
    private UUID messageId;
    private UUID sessionId;
    private String sender;
    private String content;
    private Map<String, Object> retrievedContext;
    private LocalDateTime timestamp;
}

