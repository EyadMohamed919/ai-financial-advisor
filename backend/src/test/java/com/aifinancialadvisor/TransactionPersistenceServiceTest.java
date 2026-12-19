package com.aifinancialadvisor;

import com.aifinancialadvisor.transaction.*;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionPersistenceServiceTest {

    private static final LocalDate TODAY = LocalDate.parse("2026-12-10");
    private static final String USER_ID = "3f6c2a1e-8b7d-4c1a-9e2f-1a2b3c4d5e6f";
    private static final TransactionDetails VALID = new TransactionDetails(
        "expense", new BigDecimal("120"), "EGP", "Food & Dining", "lunch", "KFC", "Lunch", "2026-12-09");

    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final TransactionPersistenceService persistence =
        new TransactionPersistenceService(repository, new TransactionService());

    @Test
    void testSavesConfirmedTransaction() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Transaction saved = persistence.saveConfirmedTransaction(USER_ID, VALID, true, TODAY);

        assertEquals(USER_ID, saved.getUserId());
        assertEquals(LocalDate.parse("2026-12-09"), saved.getTransactionDate());
        assertEquals(36, saved.getId().length());
    }

    @Test
    void testRejectsUnconfirmedInvalidOrBadUser() {
        assertThrows(IllegalArgumentException.class,
            () -> persistence.saveConfirmedTransaction(USER_ID, VALID, false, TODAY));
        assertThrows(IllegalArgumentException.class,
            () -> persistence.saveConfirmedTransaction(USER_ID,
                new TransactionDetails("expense", BigDecimal.ZERO, "EGP", "Shopping", null, null, null, "2026-12-09"),
                true, TODAY));
        assertThrows(IllegalArgumentException.class,
            () -> persistence.saveConfirmedTransaction("not-a-uuid", VALID, true, TODAY));
        assertThrows(IllegalArgumentException.class,
            () -> persistence.saveConfirmedTransaction(USER_ID, null, true, TODAY));

        verify(repository, never()).save(any());
    }
}
