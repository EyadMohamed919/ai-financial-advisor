package com.aifinancialadvisor.transaction;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class TransactionProcessor {

    public static final String NOT_A_TRANSACTION =
        "I could not find a transaction in this message. What did you spend, receive, save or transfer?";

    private final TransactionExtractor extractor;
    private final TransactionService service;

    public TransactionProcessor(TransactionExtractor extractor, TransactionService service) {
        this.extractor = extractor;
        this.service = service;
    }

    // Process a message, optionally completing an earlier draft
    public TransactionResult process(String message, TransactionDetails existingTransaction, LocalDate today) {

        TransactionDetails extracted = extractor.extract(message, today.toString());

        // Nothing found in a new message: it is not a transaction (e.g. a goal sent here by mistake)
        if (existingTransaction == null
            && (extracted == null || (extracted.transactionType() == null && extracted.amount() == null))) {
            return new TransactionResult(
                TransactionStatus.INCOMPLETE,
                null,
                List.of("transactionType", "amount"),
                NOT_A_TRANSACTION);
        }

        TransactionDetails transaction = service.defaultDateToToday(
            service.normalizeCategory(service.mergeTransactions(existingTransaction, extracted)),
            today);

        List<String> missingFields = service.getMissingFields(transaction);
        if (!missingFields.isEmpty()) {
            return new TransactionResult(
                TransactionStatus.INCOMPLETE,
                transaction,
                missingFields,
                service.generateFollowUpQuestion(missingFields));
        }

        if (!service.isValid(transaction, today)) {
            return new TransactionResult(
                TransactionStatus.INVALID,
                transaction,
                List.of(),
                "Please provide a valid amount, currency and date.");
        }

        return new TransactionResult(
            TransactionStatus.VALID,
            transaction,
            List.of(),
            "I will record " + transaction.transactionType() + " of "
                + transaction.amount().stripTrailingZeros().toPlainString() + " " + transaction.currency()
                + " (" + transaction.category() + ") on " + transaction.transactionDate()
                + ". Do you confirm?");
    }
}
