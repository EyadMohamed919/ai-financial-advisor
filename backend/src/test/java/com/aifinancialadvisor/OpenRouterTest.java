package com.aifinancialadvisor;

import com.aifinancialadvisor.config.AiConfig;
import dev.langchain4j.model.chat.ChatModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class OpenRouterTest {

    @Test
    void testConnection() {

        // Create the configured AI model
        ChatModel model = new AiConfig().chatModel();

        // Send a simple prompt
        String response = model.chat(
            "Reply with: Connection successful"
        );

        // Display the model response
        System.out.println("AI Response: " + response);

        // Verify that the model returned a response
        assertFalse(response.isBlank());
    }
}