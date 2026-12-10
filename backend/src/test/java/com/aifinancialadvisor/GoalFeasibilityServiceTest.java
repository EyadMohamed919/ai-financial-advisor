package com.aifinancialadvisor;

import com.aifinancialadvisor.goal.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GoalFeasibilityServiceTest {

    private final GoalFeasibilityService service =
        new GoalFeasibilityService(new GoalService());

    private final GoalDetails goal = new GoalDetails(
        "Car",
        new BigDecimal("120000"),
        "EGP",
        12
    );

    // Test 1: Affordable goal
    @Test
    void testFeasibleGoal() {

        GoalFinancialContext finances =
            new GoalFinancialContext(
                new BigDecimal("25000"),
                new BigDecimal("10000"),
                BigDecimal.ZERO,
                "EGP"
            );

        GoalFeasibility result =
            service.analyze(goal, finances);

        assertTrue(result.feasible());

        assertEquals(
            new BigDecimal("10000.00"),
            result.requiredMonthlySavings()
        );
    }

    // Test 2: Existing savings reduce required savings
    @Test
    void testExistingSavings() {

        GoalFinancialContext finances =
            new GoalFinancialContext(
                new BigDecimal("20000"),
                new BigDecimal("10000"),
                new BigDecimal("60000"),
                "EGP"
            );

        GoalFeasibility result =
            service.analyze(goal, finances);

        assertEquals(
            new BigDecimal("60000"),
            result.remainingAmount()
        );

        assertEquals(
            new BigDecimal("5000.00"),
            result.requiredMonthlySavings()
        );

        assertTrue(result.feasible());
    }

    // Test 3: Unaffordable goal and alternative duration
    @Test
    void testInfeasibleGoal() {

        GoalFinancialContext finances =
            new GoalFinancialContext(
                new BigDecimal("15000"),
                new BigDecimal("10000"),
                BigDecimal.ZERO,
                "EGP"
            );

        GoalFeasibility result =
            service.analyze(goal, finances);

        assertFalse(result.feasible());

        assertEquals(
            new BigDecimal("5000.00"),
            result.monthlyShortfall()
        );

        assertEquals(
            24,
            result.suggestedDurationMonths()
        );
    }

    // Test 4: No disposable income
    @Test
    void testNoDisposableIncome() {

        GoalFinancialContext finances =
            new GoalFinancialContext(
                new BigDecimal("10000"),
                new BigDecimal("12000"),
                BigDecimal.ZERO,
                "EGP"
            );

        GoalFeasibility result =
            service.analyze(goal, finances);

        assertFalse(result.feasible());
        assertNull(result.suggestedDurationMonths());
    }

    // Test 5: Goal already achieved
    @Test
    void testGoalAlreadyAchieved() {

        GoalFinancialContext finances =
            new GoalFinancialContext(
                new BigDecimal("10000"),
                new BigDecimal("5000"),
                new BigDecimal("150000"),
                "EGP"
            );

        GoalFeasibility result =
            service.analyze(goal, finances);

        assertTrue(result.feasible());

        assertEquals(
            0,
            result.remainingAmount().signum()
        );

        assertEquals(0, result.suggestedDurationMonths());
    }

    // Test 6: Different currencies
    @Test
    void testCurrencyMismatch() {

        GoalFinancialContext finances =
            new GoalFinancialContext(
                new BigDecimal("2000"),
                new BigDecimal("1000"),
                BigDecimal.ZERO,
                "USD"
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.analyze(goal, finances)
        );
    }

    // Test 7: Invalid financial information
    @Test
    void testInvalidFinances() {

        GoalFinancialContext finances =
            new GoalFinancialContext(
                new BigDecimal("-10000"),
                new BigDecimal("5000"),
                BigDecimal.ZERO,
                "EGP"
            );

        assertThrows(
            IllegalArgumentException.class,
            () -> service.analyze(goal, finances)
        );
    }
}