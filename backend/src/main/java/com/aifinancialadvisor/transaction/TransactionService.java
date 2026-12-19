package com.aifinancialadvisor.transaction;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    public static final Set<String> EXPENSE_CATEGORIES = Set.of(
        "Bills & Utilities", "Education", "Entertainment", "Food & Dining",
        "Groceries", "Healthcare", "Shopping", "Transportation");

    public static final Set<String> INCOME_CATEGORIES = Set.of(
        "Business Income", "Freelance", "Gifts", "Rental Income", "Salary");

    public static final String OTHER = "Other";

    private static final Map<String, Set<String>> CATEGORIES_BY_TYPE = Map.of(
        "expense", EXPENSE_CATEGORIES,
        "income", INCOME_CATEGORIES,
        "savings", Set.of(),
        "transfer", Set.of());

    // Identify missing transaction information
    public List<String> getMissingFields(TransactionDetails transaction) {

        List<String> missingFields = new ArrayList<>();

        if (isBlank(transaction.transactionType())) {
            missingFields.add("transactionType");
        }
        if (transaction.amount() == null) {
            missingFields.add("amount");
        }
        if (isBlank(transaction.currency())) {
            missingFields.add("currency");
        }
        if (isBlank(transaction.transactionDate())) {
            missingFields.add("transactionDate");
        }
        return missingFields;
    }

    // Validate a complete transaction; today is passed in so "future" is judged in the user's time zone
    public boolean isValid(TransactionDetails transaction, LocalDate today) {

        if (!getMissingFields(transaction).isEmpty()) {
            return false;
        }

        Set<String> categories = CATEGORIES_BY_TYPE.get(transaction.transactionType());
        if (categories == null || transaction.amount().signum() <= 0) {
            return false;
        }
        String category = transaction.category();
        if (!OTHER.equals(category) && !categories.contains(category)) {
            return false;
        }

        try {
            Currency.getInstance(transaction.currency());
            return !LocalDate.parse(transaction.transactionDate()).isAfter(today);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            return false;
        }
    }

    // Combine an earlier draft with newly extracted information
    public TransactionDetails mergeTransactions(TransactionDetails existing, TransactionDetails updates) {

        if (existing == null) {
            return updates;
        }

        return new TransactionDetails(
            pick(updates.transactionType(), existing.transactionType()),
            updates.amount() != null ? updates.amount() : existing.amount(),
            pick(updates.currency(), existing.currency()),
            pick(updates.category(), existing.category()),
            pick(updates.item(), existing.item()),
            pick(updates.merchant(), existing.merchant()),
            pick(updates.description(), existing.description()),
            pick(updates.transactionDate(), existing.transactionDate())
        );
    }

    // No date mentioned in the whole conversation means the transaction happened today
    public TransactionDetails defaultDateToToday(TransactionDetails transaction, LocalDate today) {

        if (!isBlank(transaction.transactionDate())) {
            return transaction;
        }

        return new TransactionDetails(
            transaction.transactionType(), transaction.amount(), transaction.currency(),
            transaction.category(), transaction.item(), transaction.merchant(),
            transaction.description(), today.toString());
    }

    // Unknown or missing categories become Other instead of failing validation
    public TransactionDetails normalizeCategory(TransactionDetails transaction) {

        Set<String> categories = CATEGORIES_BY_TYPE.get(transaction.transactionType());
        boolean known = categories != null && categories.contains(transaction.category());
        if (known || OTHER.equals(transaction.category())) {
            return transaction;
        }

        return new TransactionDetails(
            transaction.transactionType(), transaction.amount(), transaction.currency(), OTHER,
            transaction.item(), transaction.merchant(), transaction.description(),
            transaction.transactionDate());
    }

    // Generate a question for missing information
    public String generateFollowUpQuestion(List<String> missingFields) {

        if (missingFields.isEmpty()) {
            return "";
        }

        return switch (missingFields.getFirst()) {
            case "amount" -> "How much was it?";
            case "transactionType" -> "Was this money you spent, received, saved or transferred?";
            case "currency" -> "Which currency was it in?";
            case "transactionDate" -> "When did this transaction happen?";
            default -> "Could you provide more information?";
        };
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String pick(String preferred, String fallback) {
        return isBlank(preferred) ? fallback : preferred;
    }
}
