package com.aifinancialadvisor.transaction;

import java.math.BigDecimal;

import dev.langchain4j.model.output.structured.Description;

// Information extracted from a user message. Mirrors the columns of the transactions table.
public record TransactionDetails(
    @Description("income, expense, savings or transfer") String transactionType,
    @Description("positive amount, null if not given") BigDecimal amount,
    @Description("ISO currency code such as EGP or USD, null if not given") String currency,
    @Description("one of the allowed category labels") String category,
    @Description("what was bought or received, null if not given") String item,
    @Description("shop or company name, null if not given") String merchant,
    @Description("short description of the transaction") String description,
    @Description("ISO date YYYY-MM-DD") String transactionDate
) {
}
