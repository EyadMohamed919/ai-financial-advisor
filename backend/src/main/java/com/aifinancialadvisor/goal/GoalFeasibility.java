package com.aifinancialadvisor.goal;

import java.math.BigDecimal;

public record GoalFeasibility(
    BigDecimal remainingAmount,
    BigDecimal requiredMonthlySavings,
    BigDecimal disposableIncome,
    BigDecimal monthlyShortfall,
    boolean feasible,
    Integer suggestedDurationMonths,
    String message
) {
}