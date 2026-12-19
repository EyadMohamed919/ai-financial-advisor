package com.aifinancialadvisor;

import com.aifinancialadvisor.transaction.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TransactionProcessorTest {

    private static final LocalDate TODAY = LocalDate.parse("2026-12-10");

    private final TransactionService service = new TransactionService();

    @Test
    void testValidTransaction() {
        TransactionExtractor extractor = (message, today) -> new TransactionDetails(
            "expense", new BigDecimal("120"), "EGP", "Food & Dining", "lunch", "KFC", "Lunch", "2026-12-09");

        TransactionResult result = new TransactionProcessor(extractor, service)
            .process("Spent 120 on lunch at KFC yesterday", null, TODAY);

        assertEquals(TransactionStatus.VALID, result.status());
        assertEquals("I will record expense of 120 EGP (Food & Dining) on 2026-12-09. Do you confirm?",
            result.message());
    }

    @Test
    void testMissingAmountThenFollowUp() {
        TransactionExtractor first = (message, today) -> new TransactionDetails(
            "expense", null, "EGP", "Bills & Utilities", "Electricity", null, "Electricity bill", null);

        TransactionResult draft = new TransactionProcessor(first, service)
            .process("dafa3t el kahraba", null, TODAY);

        assertEquals(TransactionStatus.INCOMPLETE, draft.status());
        assertEquals("How much was it?", draft.message());
        assertEquals("2026-12-10", draft.transaction().transactionDate());

        TransactionExtractor second = (message, today) -> new TransactionDetails(
            null, new BigDecimal("300"), null, null, null, null, null, null);

        TransactionResult completed = new TransactionProcessor(second, service)
            .process("300", draft.transaction(), TODAY);

        assertEquals(TransactionStatus.VALID, completed.status());
        assertEquals("Bills & Utilities", completed.transaction().category());
    }

    @Test
    void testZeroAmountIsInvalid() {
        TransactionExtractor extractor = (message, today) -> new TransactionDetails(
            "expense", BigDecimal.ZERO, "EGP", "Shopping", null, null, null, "2026-12-10");

        TransactionResult result = new TransactionProcessor(extractor, service).process("bought stuff", null, TODAY);

        assertEquals(TransactionStatus.INVALID, result.status());
    }

    @Test
    void testTodayIsPassedToExtractor() {
        String[] seen = new String[1];
        TransactionExtractor extractor = (message, today) -> {
            seen[0] = today;
            return new TransactionDetails("income", new BigDecimal("15000"), "EGP", "Salary",
                null, null, null, null);
        };

        new TransactionProcessor(extractor, service).process("Received 15000 salary", null, TODAY);

        assertEquals("2026-12-10", seen[0]);
    }

    @Test
    void testGoalMessageIsNotATransaction() {
        TransactionExtractor extractor = (message, today) ->
            new TransactionDetails(null, null, null, null, null, null, null, null);

        TransactionResult result = new TransactionProcessor(extractor, service)
            .process("I want to save 200000 EGP for a car in 2 years", null, TODAY);

        assertEquals(TransactionStatus.INCOMPLETE, result.status());
        assertNull(result.transaction());
        assertEquals(TransactionProcessor.NOT_A_TRANSACTION, result.message());
    }
}
