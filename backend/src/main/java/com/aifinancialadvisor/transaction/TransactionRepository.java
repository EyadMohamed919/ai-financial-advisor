package com.aifinancialadvisor.transaction;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

    // Newest first
    List<Transaction> findByUserIdOrderByTransactionDateDescCreatedAtDesc(String userId);
}
