package com.aifinancialadvisor;

import com.aifinancialadvisor.goal.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GoalProcessorTest {

    private final GoalService service = new GoalService();

    // Test 1: Valid goal
    @Test
    void testValidGoal() {

        GoalExtractor extractor = message ->
            new GoalDetails(
                "Car",
                new BigDecimal("120000"),
                "EGP",
                24
            );

        GoalProcessor processor =
            new GoalProcessor(extractor, service);

        GoalResult result = processor.process(
            "I want to buy a car."
        );

        assertEquals(GoalStatus.VALID, result.status());

        assertEquals(
            new BigDecimal("5000.00"),
            result.monthlySavings()
        );

        assertTrue(result.missingFields().isEmpty());

        System.out.println(result);
    }

    // Test 2: Incomplete goal
    @Test
    void testIncompleteGoal() {

        GoalExtractor extractor = message ->
            new GoalDetails("Car", null, null, null);

        GoalProcessor processor =
            new GoalProcessor(extractor, service);

        GoalResult result = processor.process(
            "I want to buy a car."
        );

        assertEquals(
            GoalStatus.INCOMPLETE,
            result.status()
        );

        assertEquals(
            List.of(
                "targetAmount",
                "currency",
                "durationMonths"
            ),
            result.missingFields()
        );

        assertNull(result.monthlySavings());

        System.out.println(result);
    }

    // Test 3: Invalid goal
    @Test
    void testInvalidGoal() {

        GoalExtractor extractor = message ->
            new GoalDetails(
                "Car",
                new BigDecimal("-120000"),
                "EGP",
                24
            );

        GoalProcessor processor =
            new GoalProcessor(extractor, service);

        GoalResult result = processor.process(
            "I want to buy a car."
        );

        assertEquals(
            GoalStatus.INVALID,
            result.status()
        );

        assertNull(result.monthlySavings());

        System.out.println(result);
    }
}