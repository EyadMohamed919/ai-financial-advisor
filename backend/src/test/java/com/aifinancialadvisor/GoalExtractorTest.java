package com.aifinancialadvisor;

import com.aifinancialadvisor.config.AiConfig;
import com.aifinancialadvisor.goal.GoalDetails;
import com.aifinancialadvisor.goal.GoalExtractor;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GoalExtractorTest {

    @Test
    void testGoalExtraction() {

        // Create AI configuration
        AiConfig config = new AiConfig();

        // Create the goal extractor
        GoalExtractor extractor =
            config.goalExtractor(config.chatModel());

        // Sample user message
        String message =
            "I want to save 120000 EGP for a car in 2 years.";

        // Extract structured goal information
        GoalDetails result = extractor.extract(message);

        // Display extracted information
        System.out.println("Goal: " + result.goalName());
        System.out.println("Amount: " + result.targetAmount());
        System.out.println("Currency: " + result.currency());
        System.out.println("Months: " + result.durationMonths());

        // Verify extracted information
        assertNotNull(result.goalName());

        assertEquals(
            0,
            new BigDecimal("120000")
                .compareTo(result.targetAmount())
        );

        assertEquals("EGP", result.currency());
        assertEquals(24, result.durationMonths());
    }
}