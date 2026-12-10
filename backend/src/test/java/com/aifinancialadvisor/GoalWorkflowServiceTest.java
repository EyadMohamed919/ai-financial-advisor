package com.aifinancialadvisor;

import com.aifinancialadvisor.goal.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GoalWorkflowServiceTest {

    private final String userId =
        UUID.randomUUID().toString();

    private final GoalService goalService =
        new GoalService();

    private final GoalRepository repository =
        mock(GoalRepository.class);

    private final GoalFeasibilityService feasibilityService =
        new GoalFeasibilityService(goalService);

    private final GoalPersistenceService persistenceService =
        new GoalPersistenceService(
            repository,
            feasibilityService
        );

    private final GoalDetails goal = new GoalDetails(
        "Car",
        new BigDecimal("120000"),
        "EGP",
        12
    );

    private final GoalFinancialContext finances =
        new GoalFinancialContext(
            new BigDecimal("25000"),
            new BigDecimal("10000"),
            new BigDecimal("60000"),
            "EGP"
        );

    // Simulate AI extraction
    private final GoalExtractor extractor =
        message -> goal;

    private final GoalProcessor processor =
        new GoalProcessor(extractor, goalService);

    private final GoalWorkflowService workflow =
        new GoalWorkflowService(
            processor,
            feasibilityService,
            persistenceService
        );

    // Test 1: Complete financial workflow
    @Test
    void testFeasibleWorkflow() {

        GoalWorkflowResult result =
            workflow.processMessage(
                "I want to buy a car",
                null,
                finances
            );

        assertTrue(result.readyForConfirmation());
        assertTrue(result.feasibility().feasible());

        assertEquals(
            new BigDecimal("5000.00"),
            result.feasibility().requiredMonthlySavings()
        );

        // Processing must not automatically save anything
        verifyNoInteractions(repository);
    }

    // Test 2: Missing financial profile
    @Test
    void testMissingFinancialProfile() {

        GoalWorkflowResult result =
            workflow.processMessage(
                "I want to buy a car",
                null,
                null
            );

        assertFalse(result.readyForConfirmation());
        assertNull(result.feasibility());
    }

    // Test 3: Confirm and save goal
    @Test
    void testConfirmedGoal() {

        when(repository.save(any(Goal.class)))
            .thenAnswer(invocation ->
                invocation.getArgument(0)
            );

        Goal saved = workflow.confirmGoal(
            userId,
            goal,
            finances,
            true
        );

        assertNotNull(saved.getId());
        assertEquals(userId, saved.getUserId());
        assertEquals("ACTIVE", saved.getStatus());

        assertEquals(
            new BigDecimal("5000.00"),
            saved.getMonthlySavings()
        );

        verify(repository).save(any(Goal.class));
    }

    // Test 4: Reject saving without confirmation
    @Test
    void testUnconfirmedGoal() {

        assertThrows(
            IllegalArgumentException.class,
            () -> workflow.confirmGoal(
                userId,
                goal,
                finances,
                false
            )
        );

        verifyNoInteractions(repository);
    }

    // Test 5: Reject an unaffordable goal
    @Test
    void testUnaffordableGoal() {

        GoalFinancialContext lowIncome =
            new GoalFinancialContext(
                new BigDecimal("10000"),
                new BigDecimal("9000"),
                BigDecimal.ZERO,
                "EGP"
            );

        GoalWorkflowResult result =
            workflow.processMessage(
                "I want to buy a car",
                null,
                lowIncome
            );

        assertFalse(result.readyForConfirmation());

        assertThrows(
            IllegalArgumentException.class,
            () -> workflow.confirmGoal(
                userId,
                goal,
                lowIncome,
                true
            )
        );

        verifyNoInteractions(repository);
    }

    // Test 6: Retrieve user-specific goals
    @Test
    void testGetUserGoals() {

        Goal saved = new Goal(
            userId,
            goal,
            new BigDecimal("60000"),
            new BigDecimal("5000.00")
        );

        when(repository.findByUserId(userId))
            .thenReturn(List.of(saved));

        List<Goal> goals =
            workflow.getUserGoals(userId);

        assertEquals(1, goals.size());
        assertEquals(userId, goals.getFirst().getUserId());

        verify(repository).findByUserId(userId);
    }
}