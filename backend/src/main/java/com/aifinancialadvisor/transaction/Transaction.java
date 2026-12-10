package com.aifinancialadvisor.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions", indexes = @Index(name = "idx_user_date", columnList = "user_id, transaction_date"))
public class Transaction {

    @Id
    @Column(length = 36, nullable = false)
    private String id;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "transaction_type", nullable = false,
            columnDefinition = "ENUM('income','expense','savings','transfer')")
    private String transactionType;

    @Column(precision = 19, scale = 4, nullable = false)
    private BigDecimal amount;

    @Column(length = 3, nullable = false)
    private String currency;

    @Column(length = 50, nullable = false)
    private String category;

    @Column(length = 255)
    private String item;

    @Column(length = 255)
    private String merchant;

    @Column(length = 500)
    private String description;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Required by JPA
    protected Transaction() {
    }

    public Transaction(String userId, TransactionDetails details) {
        this.id = UUID.randomUUID().toString();
        this.userId = userId;
        this.transactionType = details.transactionType();
        this.amount = details.amount();
        this.currency = details.currency();
        this.category = details.category();
        this.item = details.item();
        this.merchant = details.merchant();
        this.description = details.description();
        this.transactionDate = LocalDate.parse(details.transactionDate());
        this.createdAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public String getUserId() { return userId; }
    public String getTransactionType() { return transactionType; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getCategory() { return category; }
    public String getItem() { return item; }
    public String getMerchant() { return merchant; }
    public String getDescription() { return description; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
