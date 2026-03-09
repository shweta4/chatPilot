package com.chatagent.chathistory.controller;

import com.chatagent.chathistory.dto.CreateMessageRequest;
import com.chatagent.chathistory.dto.MessageResponse;
import com.chatagent.chathistory.service.ChatMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions/{session_id}/messages")
@RequiredArgsConstructor
@Tag(name = "Messages", description = "API for managing chat messages")
public class MessageController {

    private final ChatMessageService messageService;

    @PostMapping
    @Operation(summary = "Add a message to a session")
    public ResponseEntity<MessageResponse> createMessage(
            @PathVariable("session_id") UUID sessionId,
            @Valid @RequestBody CreateMessageRequest request) {
        MessageResponse response = messageService.createMessage(sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Retrieve messages for a session")
    public ResponseEntity<Page<MessageResponse>> getMessages(
            @PathVariable("session_id") UUID sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<MessageResponse> messages = messageService.getMessagesBySessionId(sessionId, pageable);
        return ResponseEntity.ok(messages);
    }
}

