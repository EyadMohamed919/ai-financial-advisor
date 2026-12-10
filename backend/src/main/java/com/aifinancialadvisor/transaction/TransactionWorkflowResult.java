package com.aifinancialadvisor.transaction;

public record TransactionWorkflowResult(
    TransactionResult processingResult,
    boolean readyForConfirmation,
    String message
) {
}
