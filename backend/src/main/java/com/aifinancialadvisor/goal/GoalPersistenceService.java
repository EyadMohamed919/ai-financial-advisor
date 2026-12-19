package com.aifinancialadvisor.goal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GoalPersistenceService {

    private final GoalRepository repository;
    private final GoalFeasibilityService feasibilityService;

    public GoalPersistenceService(
        GoalRepository repository,
        GoalFeasibilityService feasibilityService
    ) {
        this.repository = repository;
        this.feasibilityService = feasibilityService;
    }

    // Store a goal only after explicit user confirmation
    @Transactional
    public Goal saveConfirmedGoal(
        String userId,
        GoalDetails details,
        GoalFinancialContext finances,
        boolean confirmed
    ) {

        validateUserId(userId);

        if (!confirmed) {
            throw new IllegalArgumentException(
                "The user must confirm the goal before saving."
            );
        }

        // Recalculate feasibility before storing
        GoalFeasibility feasibility =
            feasibilityService.analyze(details, finances);

        if (!feasibility.feasible()) {
            throw new IllegalArgumentException(
                "An unaffordable goal cannot be activated."
            );
        }

        Goal goal = new Goal(
            userId,
            details,
            finances.existingSavings(),
            feasibility.requiredMonthlySavings()
        );

        return repository.save(goal);
    }

    // Retrieve all goals belonging to a user
    @Transactional(readOnly = true)
    public List<Goal> getUserGoals(String userId) {

        validateUserId(userId);

        return repository.findByUserId(userId);
    }

    // Retrieve an individual goal
    @Transactional(readOnly = true)
    public Goal getGoal(
        String userId,
        String goalId
    ) {

        validateUserId(userId);

        return repository
            .findByIdAndUserId(goalId, userId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Goal not found."
                )
            );
    }

    // Validate UUID format
    private void validateUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                "User ID is required."
            );
        }

        UUID.fromString(userId);
    }
}