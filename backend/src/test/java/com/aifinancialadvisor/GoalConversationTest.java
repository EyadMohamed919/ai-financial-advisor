package com.aifinancialadvisor;

import com.aifinancialadvisor.goal.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GoalConversationTest {

    private final GoalService service = new GoalService();

    // Simulate a conversation with multiple messages
    @Test
    void testMultiTurnConversation() {

        // Simulate AI extraction for each message
        GoalExtractor extractor = message -> switch (message) {

            case "I want to buy a car" ->
                new GoalDetails(
                    "Car", null, null, null
                );

            case "200000 EGP" ->
                new GoalDetails(
                    null,
                    new BigDecimal("200000"),
                    "EGP",
                    null
                );

            case "2 years" ->
                new GoalDetails(
                    null, null, null, 24
                );

            default ->
                new GoalDetails(
                    null, null, null, null
                );
        };

        GoalProcessor processor =
            new GoalProcessor(extractor, service);

        // First message
        GoalResult first = processor.process(
            "I want to buy a car"
        );

        assertEquals(
            GoalStatus.INCOMPLETE, first.status()
        );

        System.out.println(first.message());

        // Second message
        GoalResult second = processor.process(
            "200000 EGP",
            first.goal()
        );

        assertEquals(
            GoalStatus.INCOMPLETE, second.status()
        );

        assertEquals("Car", second.goal().goalName());

        System.out.println(second.message());

        // Third message
        GoalResult third = processor.process(
            "2 years",
            second.goal()
        );

        assertEquals(
            GoalStatus.VALID, third.status()
        );

        assertEquals("Car", third.goal().goalName());

        assertEquals(
            new BigDecimal("8333.34"),
            third.monthlySavings()
        );

        System.out.println(third.message());
    }

    // Verify that users can correct previous information
    @Test
    void testGoalCorrection() {

        GoalDetails existing = new GoalDetails(
            "Car",
            new BigDecimal("200000"),
            "EGP",
            24
        );

        GoalDetails updates = new GoalDetails(
            null,
            new BigDecimal("300000"),
            null,
            null
        );

        GoalDetails merged =
            service.mergeGoals(existing, updates);

        assertEquals("Car", merged.goalName());

        assertEquals(
            new BigDecimal("300000"),
            merged.targetAmount()
        );

        assertEquals("EGP", merged.currency());
        assertEquals(24, merged.durationMonths());

        assertEquals(
            new BigDecimal("12500.00"),
            service.calculateMonthlySavings(merged)
        );
    }
}