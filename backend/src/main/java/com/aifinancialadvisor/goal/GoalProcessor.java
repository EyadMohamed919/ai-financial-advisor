package com.aifinancialadvisor.goal;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GoalProcessor {

    private final GoalExtractor extractor;
    private final GoalService service;

    // Constructor dependency injection
    public GoalProcessor(
        GoalExtractor extractor,
        GoalService service
    ) {
        this.extractor = extractor;
        this.service = service;
    }

    // Process a financial goal from a user message
    // Process a new financial goal
public GoalResult process(String message) {

    return process(message, null);
}

// Process a financial goal with previous information
public GoalResult process(
    String message,
    GoalDetails existingGoal
) {

    // Extract new information
    GoalDetails extractedGoal =
        extractor.extract(message);

    // Combine previous and new information
    GoalDetails goal = service.mergeGoals(
        existingGoal,
        extractedGoal
    );

        // Step 2: Check for missing information
        List<String> missingFields =
            service.getMissingFields(goal);

        if (!missingFields.isEmpty()) {

            return new GoalResult(
                GoalStatus.INCOMPLETE,
                goal,
                missingFields,
                null,
                service.generateFollowUpQuestion(missingFields)
            );
        }

        // Step 3: Validate the extracted information
        if (!service.isValid(goal)) {

            return new GoalResult(
                GoalStatus.INVALID,
                goal,
                List.of(),
                null,
                "Please provide a valid amount, currency and duration."
            );
        }

        // Step 4: Calculate required monthly savings
        BigDecimal monthlySavings =
            service.calculateMonthlySavings(goal);

        // Step 5: Return the processed result
        return new GoalResult(
            GoalStatus.VALID,
            goal,
            List.of(),
            monthlySavings,
            "You need to save " + monthlySavings
                + " " + goal.currency()
                + " per month to reach your goal."
        );
    }
}