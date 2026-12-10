package com.aifinancialadvisor.goal;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

@Service
public class GoalFeasibilityService {

    private final GoalService goalService;

    public GoalFeasibilityService(GoalService goalService) {
        this.goalService = goalService;
    }

    // Analyze the financial feasibility of a goal
    public GoalFeasibility analyze(
        GoalDetails goal,
        GoalFinancialContext finances
    ) {

        // Validate the goal
        if (goal == null || !goalService.isValid(goal)) {
            throw new IllegalArgumentException(
                "The financial goal is incomplete or invalid."
            );
        }

        // Validate the user's financial information
        validateFinances(finances);

        // Avoid comparing amounts in different currencies
        if (!goal.currency().equals(finances.currency())) {
            throw new IllegalArgumentException(
                "Goal and financial information must use the same currency."
            );
        }

        int scale = Currency.getInstance(goal.currency())
            .getDefaultFractionDigits();

        if (scale < 0) {
            throw new IllegalArgumentException(
                "Unsupported currency."
            );
        }

        // Calculate the amount still required
        BigDecimal remainingAmount = goal.targetAmount()
            .subtract(finances.existingSavings())
            .max(BigDecimal.ZERO);

        // Calculate monthly income remaining after expenses
        BigDecimal disposableIncome = finances.monthlyIncome()
            .subtract(finances.monthlyExpenses());

        // Amount actually available for savings
        BigDecimal availableSavings =
            disposableIncome.max(BigDecimal.ZERO);

        // Calculate monthly savings required
        BigDecimal requiredMonthlySavings =
            remainingAmount.divide(
                BigDecimal.valueOf(goal.durationMonths()),
                scale,
                RoundingMode.CEILING
            );

        // Calculate monthly shortfall
        BigDecimal monthlyShortfall =
            requiredMonthlySavings
                .subtract(availableSavings)
                .max(BigDecimal.ZERO);

        // Determine whether the goal is achievable
        boolean feasible = remainingAmount.signum() == 0
            || availableSavings.compareTo(
                requiredMonthlySavings
            ) >= 0;

        Integer suggestedDurationMonths = null;
        String message;

        // Case 1: Goal already achieved
        if (remainingAmount.signum() == 0) {

            suggestedDurationMonths = 0;

            message =
                "You already have enough savings for this goal.";

        // Case 2: Goal is financially feasible
        } else if (feasible) {

            suggestedDurationMonths = goal.durationMonths();

            message =
                "Based on your available monthly income, "
                + "this goal is achievable. You need to save "
                + requiredMonthlySavings + " "
                + goal.currency() + " per month.";

        // Case 3: No available monthly savings
        } else if (availableSavings.signum() == 0) {

            message =
                "You currently have no disposable income "
                + "available for this goal.";

        // Case 4: Goal needs a longer duration
        } else {

            BigDecimal months = remainingAmount.divide(
                availableSavings,
                0,
                RoundingMode.CEILING
            );

            if (months.compareTo(
                BigDecimal.valueOf(Integer.MAX_VALUE)
            ) <= 0) {

                suggestedDurationMonths = months.intValueExact();
            }

            message =
                "Your current monthly savings capacity "
                + "is insufficient for the selected duration. "
                + "Your monthly shortfall is "
                + monthlyShortfall + " "
                + goal.currency() + ".";

            if (suggestedDurationMonths != null) {
                message += " Consider extending the duration to "
                    + suggestedDurationMonths + " months.";
            }
        }

        return new GoalFeasibility(
            remainingAmount,
            requiredMonthlySavings,
            disposableIncome,
            monthlyShortfall,
            feasible,
            suggestedDurationMonths,
            message
        );
    }

    // Ensure financial values are available and non-negative
    private void validateFinances(
        GoalFinancialContext finances
    ) {

        if (finances == null
            || finances.monthlyIncome() == null
            || finances.monthlyExpenses() == null
            || finances.existingSavings() == null
            || finances.currency() == null) {

            throw new IllegalArgumentException(
                "Financial information is incomplete."
            );
        }

        if (finances.monthlyIncome().signum() < 0
            || finances.monthlyExpenses().signum() < 0
            || finances.existingSavings().signum() < 0) {

            throw new IllegalArgumentException(
                "Financial values cannot be negative."
            );
        }
    }
}