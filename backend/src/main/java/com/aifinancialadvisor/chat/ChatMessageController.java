package com.aifinancialadvisor.chat;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
public class ChatMessageController {

    private final ChatMessageRepository repository;

    public ChatMessageController(ChatMessageRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/user/{userId}")
    public List<ChatMessage> getUserMessages(@PathVariable UUID userId) {
        return repository.findByUserIdOrderByCreatedAtAsc(userId);
    }

    @PostMapping
    public ChatMessage createMessage(@RequestBody ChatMessage message) {
        return repository.save(message);
    }

    @PatchMapping("/{id}/feedback")
    public ResponseEntity<ChatMessage> updateFeedback(@PathVariable UUID id, @RequestParam Byte feedback) {
        return repository.findById(id).map(msg -> {msg.setFeedback(feedback); return ResponseEntity.ok(repository.save(msg));}).orElse(ResponseEntity.notFound().build());
    }
}

