package com.aifinancialadvisor.goal;

import java.math.BigDecimal;

public record GoalFinancialContext(
    BigDecimal monthlyIncome,
    BigDecimal monthlyExpenses,
    BigDecimal existingSavings,
    String currency
) {
}