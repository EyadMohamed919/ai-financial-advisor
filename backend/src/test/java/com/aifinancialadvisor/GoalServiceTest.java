package com.aifinancialadvisor;

import com.aifinancialadvisor.goal.GoalDetails;
import com.aifinancialadvisor.goal.GoalService;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GoalServiceTest {

    private final GoalService service = new GoalService();

    // Test 1: Complete and valid goal
    @Test
    void testValidGoal() {

        GoalDetails goal = new GoalDetails(
            "Car",
            new BigDecimal("120000"),
            "EGP",
            24
        );

        assertTrue(service.isComplete(goal));
        assertTrue(service.isValid(goal));

        assertEquals(
            new BigDecimal("5000.00"),
            service.calculateMonthlySavings(goal)
        );
    }

    // Test 2: Missing information
    @Test
    void testIncompleteGoal() {

        GoalDetails goal = new GoalDetails(
            "Car", null, null, null
        );

        assertFalse(service.isComplete(goal));

        assertEquals(
            List.of(
                "targetAmount",
                "currency",
                "durationMonths"
            ),
            service.getMissingFields(goal)
        );
    }

    // Test 3: Negative amount
    @Test
    void testNegativeAmount() {

        GoalDetails goal = new GoalDetails(
            "Laptop",
            new BigDecimal("-50000"),
            "EGP",
            12
        );

        assertFalse(service.isValid(goal));
    }

    // Test 4: Invalid duration
    @Test
    void testInvalidDuration() {

        GoalDetails goal = new GoalDetails(
            "Laptop",
            new BigDecimal("50000"),
            "EGP",
            0
        );

        assertFalse(service.isValid(goal));
    }

    // Test 5: Invalid currency
    @Test
    void testInvalidCurrency() {

        GoalDetails goal = new GoalDetails(
            "Laptop",
            new BigDecimal("50000"),
            "ABC",
            12
        );

        assertFalse(service.isValid(goal));
    }

    // Test 6: Decimal rounding
    @Test
    void testRounding() {

        GoalDetails goal = new GoalDetails(
            "Laptop",
            new BigDecimal("10000"),
            "EGP",
            3
        );

        assertEquals(
            new BigDecimal("3333.34"),
            service.calculateMonthlySavings(goal)
        );
    }
}