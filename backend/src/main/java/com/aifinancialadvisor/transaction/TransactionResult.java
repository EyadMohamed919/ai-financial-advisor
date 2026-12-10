package com.aifinancialadvisor.transaction;

import java.util.List;

public record TransactionResult(
    TransactionStatus status,
    TransactionDetails transaction,
    List<String> missingFields,
    String message
) {
}
