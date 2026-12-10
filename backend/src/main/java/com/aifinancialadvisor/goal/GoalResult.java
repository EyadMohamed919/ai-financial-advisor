package com.aifinancialadvisor.goal;

import java.math.BigDecimal;
import java.util.List;

public record GoalResult(
    GoalStatus status,
    GoalDetails goal,
    List<String> missingFields,
    BigDecimal monthlySavings,
    String message
) {
}