package com.chatagent.chathistory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class CreateMessageRequest {
    @NotBlank(message = "sender is required")
    private String sender;

    @NotBlank(message = "content is required")
    private String content;

    private Map<String, Object> retrievedContext;
}

