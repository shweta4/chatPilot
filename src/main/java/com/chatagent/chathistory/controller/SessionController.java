package com.chatagent.chathistory.controller;

import com.chatagent.chathistory.dto.CreateSessionRequest;
import com.chatagent.chathistory.dto.SessionResponse;
import com.chatagent.chathistory.dto.UpdateSessionRequest;
import com.chatagent.chathistory.service.ChatSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/sessions")
@RequiredArgsConstructor
@Tag(name = "Sessions", description = "API for managing chat sessions")
public class SessionController {

    private final ChatSessionService sessionService;

    @PostMapping
    @Operation(summary = "Create a new chat session")
    public ResponseEntity<SessionResponse> createSession(@Valid @RequestBody CreateSessionRequest request) {
        SessionResponse response = sessionService.createSession(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List all sessions for a user")
    public ResponseEntity<List<SessionResponse>> getSessions(@RequestParam String user_id) {
        List<SessionResponse> sessions = sessionService.getSessionsByUserId(user_id);
        return ResponseEntity.ok(sessions);
    }

    @PatchMapping("/{session_id}")
    @Operation(summary = "Update session properties")
    public ResponseEntity<SessionResponse> updateSession(
            @PathVariable("session_id") UUID sessionId,
            @RequestBody UpdateSessionRequest request) {
        SessionResponse response = sessionService.updateSession(sessionId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{session_id}")
    @Operation(summary = "Delete a session and all its messages")
    public ResponseEntity<Void> deleteSession(@PathVariable("session_id") UUID sessionId) {
        sessionService.deleteSession(sessionId);
        return ResponseEntity.noContent().build();
    }
}

