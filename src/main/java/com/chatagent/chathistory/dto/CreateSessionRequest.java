package com.chatagent.chathistory.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateSessionRequest {
    @NotBlank(message = "user_id is required")
    private String userId;
}

