package com.aifinancialadvisor.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import com.aifinancialadvisor.goal.GoalExtractor;
import dev.langchain4j.service.AiServices;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration // configuration class
public class AiConfig {

    @Bean // makes the model reusable throughout the application
    public ChatModel chatModel() { // LangChain4j's common model interface

        return OpenAiChatModel.builder() // Builds an OpenAI-compatible model connection
                .baseUrl("https://openrouter.ai/api/v1") // Connects to OpenRouter instead of OpenAI directly
                .apiKey(System.getenv("OPENROUTER_API_KEY")) // Retrieves the API key from environment variables
                .modelName(System.getenv("OPENROUTER_MODEL"))
                .temperature(0.0) // reduce randomness in the model's responses
                .build();
    }
    // Create the financial goal extraction AI service
    @Bean
    public GoalExtractor goalExtractor(ChatModel chatModel) {

        return AiServices.create(
            GoalExtractor.class,
            chatModel
        );
    }
}