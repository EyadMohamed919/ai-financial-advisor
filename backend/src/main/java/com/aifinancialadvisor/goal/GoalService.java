package com.aifinancialadvisor.goal;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

@Service
public class GoalService {

    // Identify missing goal information
    public List<String> getMissingFields(GoalDetails goal) {

        List<String> missingFields = new ArrayList<>();

        if (goal.goalName() == null ||
            goal.goalName().isBlank()) {

            missingFields.add("goalName");
        }

        if (goal.targetAmount() == null) {
            missingFields.add("targetAmount");
        }

        if (goal.currency() == null ||
            goal.currency().isBlank()) {

            missingFields.add("currency");
        }

        if (goal.durationMonths() == null) {
            missingFields.add("durationMonths");
        }

        return missingFields;
    }

    // Check whether all required information is available
    public boolean isComplete(GoalDetails goal) {

        return getMissingFields(goal).isEmpty();
    }

    // Validate the extracted goal
    public boolean isValid(GoalDetails goal) {

        if (!isComplete(goal)) {
            return false;
        }

        if (goal.targetAmount().signum() <= 0 ||
            goal.durationMonths() <= 0) {

            return false;
        }

        try {
            Currency.getInstance(goal.currency());
            return true;

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    // Calculate the required monthly savings
    public BigDecimal calculateMonthlySavings(GoalDetails goal) {

        if (!isValid(goal)) {
            throw new IllegalArgumentException(
                "Goal information is incomplete or invalid."
            );
        }

        int decimalPlaces = Currency
            .getInstance(goal.currency())
            .getDefaultFractionDigits();

        return goal.targetAmount().divide(
            BigDecimal.valueOf(goal.durationMonths()),
            Math.max(0, decimalPlaces),
            RoundingMode.CEILING
        );
    }
    // Combine existing goal information with new information
public GoalDetails mergeGoals(
    GoalDetails existing,
    GoalDetails updates
) {

    // If this is a new goal, return the extracted information
    if (existing == null) {
        return updates;
    }

    return new GoalDetails(

        // Goal name
        updates.goalName() != null &&
        !updates.goalName().isBlank()
            ? updates.goalName()
            : existing.goalName(),

        // Target amount
        updates.targetAmount() != null
            ? updates.targetAmount()
            : existing.targetAmount(),

        // Currency
        updates.currency() != null &&
        !updates.currency().isBlank()
            ? updates.currency()
            : existing.currency(),

        // Duration
        updates.durationMonths() != null
            ? updates.durationMonths()
            : existing.durationMonths()
    );
}
// Generate a question for missing information
public String generateFollowUpQuestion(
    List<String> missingFields
) {

    if (missingFields.isEmpty()) {
        return "";
    }

    return switch (missingFields.getFirst()) {

        case "goalName" ->
            "What are you saving for?";

        case "targetAmount" ->
            "How much money do you want to save in total?";

        case "currency" ->
            "Which currency would you like to use?";

        case "durationMonths" ->
            "Within how many months or years would you "
            + "like to achieve your goal?";

        default ->
            "Could you provide more information?";
    };
}
}