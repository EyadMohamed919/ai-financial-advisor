package com.aifinancialadvisor;

import com.aifinancialadvisor.transaction.TransactionAiConfig;
import com.aifinancialadvisor.transaction.TransactionDetails;
import com.aifinancialadvisor.transaction.TransactionExtractor;

import dev.langchain4j.service.AiServices;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Real LLM test: skipped unless GEMINI_API_KEY (or TRANSACTION_AI_API_KEY) is set.
class TransactionExtractorTest {

    private static final String TODAY = "2026-12-10";

    private static TransactionExtractor extractor;

    @BeforeAll
    static void setup() {
        String key = System.getenv().getOrDefault("TRANSACTION_AI_API_KEY", System.getenv("GEMINI_API_KEY"));
        assumeTrue(key != null && !key.isBlank(), "No AI API key set, skipping real LLM tests");

        extractor = AiServices.create(TransactionExtractor.class, TransactionAiConfig.chatModel(
            System.getenv().getOrDefault("TRANSACTION_AI_BASE_URL", TransactionAiConfig.GEMINI_OPENAI_URL),
            key,
            System.getenv().getOrDefault("TRANSACTION_AI_MODEL", "gemini-2.5-flash")));
    }

    @Test
    void testEnglish() {
        TransactionDetails result = extractor.extract("Spent 120 on lunch at KFC yesterday", TODAY);
        System.out.println("English: " + result);

        assertEquals("expense", result.transactionType());
        assertEquals(0, new BigDecimal("120").compareTo(result.amount()));
        assertEquals("EGP", result.currency());
        assertEquals("Food & Dining", result.category());
        assertEquals("2026-12-09", result.transactionDate());
    }

    @Test
    void testEgyptianArabic() {
        TransactionDetails result = extractor.extract("اشتريت هدوم ب ٨٠٠ جنيه امبارح", TODAY);
        System.out.println("Arabic: " + result);

        assertEquals("expense", result.transactionType());
        assertEquals(0, new BigDecimal("800").compareTo(result.amount()));
        assertEquals("Shopping", result.category());
        assertEquals("2026-12-09", result.transactionDate());
    }

    @Test
    void testIncome() {
        TransactionDetails result = extractor.extract("Received 15000 salary today", TODAY);
        System.out.println("Income: " + result);

        assertEquals("income", result.transactionType());
        assertEquals("Salary", result.category());
    }

    @Test
    void testFrancoWithoutAmount() {
        TransactionDetails result = extractor.extract("dafa3t el kahraba", TODAY);
        System.out.println("Franco: " + result);

        assertNull(result.amount());
        assertEquals("Bills & Utilities", result.category());
    }

    @Test
    void testGoalsAndPlansAreNotTransactions() {
        for (String goal : new String[] {
            "I want to save 200000 EGP for a car in 2 years",
            "عايز أحوش ٢٠٠ ألف عشان أشتري عربية",
            "3ayez a7awesh 50000 lel gawaz",
            "hasraf 500 bokra"
        }) {
            TransactionDetails result = extractor.extract(goal, TODAY);
            System.out.println("Goal: " + goal + " -> " + result);

            assertNull(result.transactionType(), goal);
            assertNull(result.amount(), goal);
        }
    }

    @Test
    void testRealSavingIsStillATransaction() {
        TransactionDetails result = extractor.extract("حوشت ١٠٠٠ جنيه النهارده", TODAY);
        System.out.println("Saving: " + result);

        assertEquals("savings", result.transactionType());
        assertEquals(0, new BigDecimal("1000").compareTo(result.amount()));
    }
}
