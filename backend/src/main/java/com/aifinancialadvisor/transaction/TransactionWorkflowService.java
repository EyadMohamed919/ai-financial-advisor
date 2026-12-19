package com.aifinancialadvisor.transaction;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;

// Main integration point for the chatbot / intent classifier.
@Service
public class TransactionWorkflowService {

    private static final ZoneId CAIRO = ZoneId.of("Africa/Cairo");

    private final TransactionProcessor processor;
    private final TransactionPersistenceService persistenceService;

    public TransactionWorkflowService(
        TransactionProcessor processor, TransactionPersistenceService persistenceService) {
        this.processor = processor;
        this.persistenceService = persistenceService;
    }

    // existingTransaction: null for a new transaction, the previous draft for a follow-up message
    public TransactionWorkflowResult processMessage(String message, TransactionDetails existingTransaction) {

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("User message cannot be empty.");
        }

        TransactionResult result = processor.process(message, existingTransaction, today());

        return new TransactionWorkflowResult(
            result, result.status() == TransactionStatus.VALID, result.message());
    }

    // Call only after the user explicitly confirmed the presented transaction
    public Transaction confirmTransaction(String userId, TransactionDetails transaction, boolean confirmed) {
        return persistenceService.saveConfirmedTransaction(userId, transaction, confirmed, today());
    }

    public List<Transaction> getUserTransactions(String userId) {
        return persistenceService.getUserTransactions(userId);
    }

    private static LocalDate today() {
        return LocalDate.now(CAIRO);
    }
}
