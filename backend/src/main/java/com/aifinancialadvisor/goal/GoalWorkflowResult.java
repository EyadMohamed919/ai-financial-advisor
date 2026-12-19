package com.aifinancialadvisor.goal;

public record GoalWorkflowResult(
    GoalResult processingResult,
    GoalFeasibility feasibility,
    boolean readyForConfirmation,
    String message
) {
}