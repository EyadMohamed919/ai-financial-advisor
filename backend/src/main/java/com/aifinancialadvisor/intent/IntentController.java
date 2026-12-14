package com.aifinancialadvisor.intent;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class IntentController {

    private final IntentService intentService;

    public IntentController(IntentService IntentService) {
        this.intentService = IntentService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> sendMessage(@RequestBody(required = false) String message) {
        if (message != null && !message.isBlank()) {
            String decision = intentService.classify(message);
            // law Transaction run transaction class functions
            // law goal run goal class functions
            return ResponseEntity.ok(Map.of("message", message, "decision", decision));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Message cannot be empty"));
        }
    }

}
