package com.aifinancialadvisor.goal;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GoalWorkflowService {

    private final GoalProcessor processor;
    private final GoalFeasibilityService feasibilityService;
    private final GoalPersistenceService persistenceService;

    public GoalWorkflowService(
        GoalProcessor processor,
        GoalFeasibilityService feasibilityService,
        GoalPersistenceService persistenceService
    ) {
        this.processor = processor;
        this.feasibilityService = feasibilityService;
        this.persistenceService = persistenceService;
    }

    // Process a new or existing financial goal
    public GoalWorkflowResult processMessage(
        String message,
        GoalDetails existingGoal,
        GoalFinancialContext finances
    ) {

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "User message cannot be empty."
            );
        }

        // Step 1: Extract and validate the goal
        GoalResult result = processor.process(
            message,
            existingGoal
        );

        // Step 2: Return follow-up question if required
        if (result.status() != GoalStatus.VALID) {

            return new GoalWorkflowResult(
                result,
                null,
                false,
                result.message()
            );
        }

        // Step 3: Ensure financial information is available
        if (finances == null
            || finances.monthlyIncome() == null
            || finances.monthlyExpenses() == null
            || finances.existingSavings() == null
            || finances.currency() == null) {

            return new GoalWorkflowResult(
                result,
                null,
                false,
                "Your goal details are complete. "
                + "Your income, expenses, currency and existing "
                + "savings are required to assess feasibility."
            );
        }

        // Step 4: Analyze financial feasibility
        GoalFeasibility feasibility =
            feasibilityService.analyze(
                result.goal(),
                finances
            );

        // Step 5: Request confirmation for feasible goals
        if (feasibility.feasible()) {

            return new GoalWorkflowResult(
                result,
                feasibility,
                true,
                feasibility.message()
                + " Would you like to confirm this goal?"
            );
        }

        // Step 6: Return an alternative plan
        return new GoalWorkflowResult(
            result,
            feasibility,
            false,
            feasibility.message()
        );
    }

    // Confirm and store a previously prepared goal
    public Goal confirmGoal(
        String userId,
        GoalDetails goal,
        GoalFinancialContext finances,
        boolean confirmed
    ) {

        return persistenceService.saveConfirmedGoal(
            userId,
            goal,
            finances,
            confirmed
        );
    }

    // Retrieve the authenticated user's goals
    public List<Goal> getUserGoals(String userId) {

        return persistenceService.getUserGoals(userId);
    }
}