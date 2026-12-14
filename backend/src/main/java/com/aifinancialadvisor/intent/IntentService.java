package com.aifinancialadvisor.intent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class IntentService {

    private static final String URL = "https://openrouter.ai/api/alpha/decisions";
    private static final String MODEL = "typesafe/jev-1.14";

    private enum IntentOption {
        GOAL("User wants to save up, plan, or asks how to afford a future purchase"),
        TRANSACTION("User is logging money already spent, paid, or earned");

        private final String explanation;

        IntentOption(String explanation) {
            this.explanation = explanation;
        }

        public String getExplanation() {
            return explanation;
        }

        public static Map<String, String> toCriteriaMap() {
            Map<String, String> criteria = new LinkedHashMap<>();
            for (IntentOption option : values()) {
                criteria.put(option.name(), option.getExplanation());
            }
            return criteria;
        }
    }

    @Value("${openrouter.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    public String classify(String message) {
        Map<String, Object> payload = Map.of(
                "model", MODEL,
                "state", message,
                "questions", Map.of(
                        "intent", Map.of(
                                "type", "choice",
                                "instructions", "Classify the user's financial intent.",
                                "criteria", IntentOption.toCriteriaMap()
                        )
                )
        );

        DecisionResponse response = restClient.post()
                .uri(URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(DecisionResponse.class);

        if (response == null || response.answers() == null || !response.answers().containsKey("intent")) {
            throw new IllegalStateException("Invalid response from OpenRouter decisions API");
        }

        String choice = response.answers().get("intent").choice();
        return IntentOption.valueOf(choice).name();
    }

    // --- Internal DTOs for JSON Deserialization ---

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record DecisionResponse(Map<String, IntentAnswer> answers) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record IntentAnswer(String choice) {}
}
