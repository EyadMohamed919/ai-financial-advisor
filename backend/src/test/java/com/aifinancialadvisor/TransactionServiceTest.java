package com.aifinancialadvisor;

import com.aifinancialadvisor.transaction.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {

    private static final LocalDate TODAY = LocalDate.parse("2026-12-10");

    private final TransactionService service = new TransactionService();

    private static TransactionDetails expense(String amount, String category, String date) {
        return new TransactionDetails("expense", amount == null ? null : new BigDecimal(amount), "EGP",
            category, "lunch", "KFC", "Lunch at KFC", date);
    }

    @Test
    void testValidExpense() {
        assertTrue(service.isValid(expense("120", "Food & Dining", "2026-12-09"), TODAY));
    }

    @Test
    void testMissingAmount() {
        TransactionDetails transaction = expense(null, "Food & Dining", "2026-12-09");

        assertEquals(List.of("amount"), service.getMissingFields(transaction));
        assertEquals("How much was it?", service.generateFollowUpQuestion(List.of("amount")));
        assertFalse(service.isValid(transaction, TODAY));
    }

    @Test
    void testInvalidValues() {
        assertFalse(service.isValid(expense("0", "Food & Dining", "2026-12-09"), TODAY));
        assertFalse(service.isValid(expense("-5", "Food & Dining", "2026-12-09"), TODAY));
        assertFalse(service.isValid(expense("120", "Salary", "2026-12-09"), TODAY));      // income category on expense
        assertFalse(service.isValid(expense("120", "Food & Dining", "2026-12-11"), TODAY)); // future date
        assertFalse(service.isValid(expense("120", "Food & Dining", "09/12/2026"), TODAY)); // not ISO
        assertFalse(service.isValid(new TransactionDetails("refund", BigDecimal.TEN, "EGP", "Other",
            null, null, null, "2026-12-09"), TODAY));
        assertFalse(service.isValid(new TransactionDetails("expense", BigDecimal.TEN, "XYZ", "Other",
            null, null, null, "2026-12-09"), TODAY));
    }

    @Test
    void testUnknownCategoryBecomesOther() {
        TransactionDetails normalized = service.normalizeCategory(expense("120", "Restaurants", "2026-12-09"));

        assertEquals("Other", normalized.category());
        assertTrue(service.isValid(normalized, TODAY));
    }

    @Test
    void testMergeKeepsDraftAndAppliesUpdates() {
        TransactionDetails draft = new TransactionDetails("expense", null, "EGP", "Bills & Utilities",
            "Electricity", null, "Electricity bill", "2026-12-08");
        TransactionDetails followUp = new TransactionDetails(null, new BigDecimal("300"), null, null,
            null, null, null, null);

        TransactionDetails merged = service.mergeTransactions(draft, followUp);

        assertEquals(new BigDecimal("300"), merged.amount());
        assertEquals("Bills & Utilities", merged.category());
        assertEquals("2026-12-08", merged.transactionDate());
    }

    @Test
    void testDateDefaultsToToday() {
        assertEquals("2026-12-10",
            service.defaultDateToToday(expense("120", "Food & Dining", null), TODAY).transactionDate());
        assertEquals("2026-12-09",
            service.defaultDateToToday(expense("120", "Food & Dining", "2026-12-09"), TODAY).transactionDate());
    }
}
