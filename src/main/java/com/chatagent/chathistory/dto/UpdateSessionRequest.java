package com.chatagent.chathistory.dto;

import lombok.Data;

@Data
public class UpdateSessionRequest {
    private String sessionName;
    private Boolean isFavorite;
}

