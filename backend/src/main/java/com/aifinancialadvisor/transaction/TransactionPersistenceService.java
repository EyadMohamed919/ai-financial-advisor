package com.aifinancialadvisor.transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionPersistenceService {

    private final TransactionRepository repository;
    private final TransactionService service;

    public TransactionPersistenceService(TransactionRepository repository, TransactionService service) {
        this.repository = repository;
        this.service = service;
    }

    // Store a transaction only after explicit user confirmation
    @Transactional
    public Transaction saveConfirmedTransaction(
        String userId, TransactionDetails details, boolean confirmed, LocalDate today) {

        validateUserId(userId);

        if (!confirmed) {
            throw new IllegalArgumentException("The user must confirm the transaction before saving.");
        }
        // Re-validate: the client sends the draft back, so it is not trusted
        if (details == null || !service.isValid(details, today)) {
            throw new IllegalArgumentException("The transaction is incomplete or invalid.");
        }

        return repository.save(new Transaction(userId, details));
    }

    @Transactional(readOnly = true)
    public List<Transaction> getUserTransactions(String userId) {

        validateUserId(userId);
        return repository.findByUserIdOrderByTransactionDateDescCreatedAtDesc(userId);
    }

    private void validateUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("User ID is required.");
        }
        UUID.fromString(userId); // throws IllegalArgumentException for a malformed id
    }
}
