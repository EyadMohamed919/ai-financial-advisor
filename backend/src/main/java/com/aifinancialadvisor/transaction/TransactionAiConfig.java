package com.aifinancialadvisor.transaction;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.model.chat.Capability;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

// The model is built here and NOT exposed as a ChatModel bean, so it never clashes with AiConfig's shared bean.
// Default: Gemini through its OpenAI-compatible endpoint. To use OpenRouter instead, set
// TRANSACTION_AI_BASE_URL=https://openrouter.ai/api/v1, TRANSACTION_AI_API_KEY and TRANSACTION_AI_MODEL.
@Configuration
public class TransactionAiConfig {

    public static final String GEMINI_OPENAI_URL = "https://generativelanguage.googleapis.com/v1beta/openai/";

    @Bean
    public TransactionExtractor transactionExtractor(
        @Value("${TRANSACTION_AI_BASE_URL:" + GEMINI_OPENAI_URL + "}") String baseUrl,
        @Value("${TRANSACTION_AI_API_KEY:${GEMINI_API_KEY:}}") String apiKey,
        @Value("${TRANSACTION_AI_MODEL:gemini-2.5-flash}") String modelName
    ) {
        return AiServices.create(TransactionExtractor.class, chatModel(baseUrl, apiKey, modelName));
    }

    public static ChatModel chatModel(String baseUrl, String apiKey, String modelName) {
        return OpenAiChatModel.builder()
            .baseUrl(baseUrl)
            // a placeholder keeps the app starting without a key; calls then fail and are reported as AI errors
            .apiKey(apiKey == null || apiKey.isBlank() ? "missing-key" : apiKey)
            .modelName(modelName)
            .temperature(0.0)
            .supportedCapabilities(Capability.RESPONSE_FORMAT_JSON_SCHEMA)
            .strictJsonSchema(true)
            .timeout(Duration.ofSeconds(60))
            .build();
    }
}
