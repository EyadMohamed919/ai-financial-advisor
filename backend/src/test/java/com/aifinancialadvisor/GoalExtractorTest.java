package com.aifinancialadvisor;

import com.aifinancialadvisor.config.AiConfig;
import com.aifinancialadvisor.goal.GoalDetails;
import com.aifinancialadvisor.goal.GoalExtractor;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GoalExtractorTest {

    private static GoalExtractor extractor;

    // Initialize the model once before running the tests
    @BeforeAll
    static void setup() {

        AiConfig config = new AiConfig();

        extractor = config.goalExtractor(
            config.chatModel()
        );
    }

    // Test 1: English
    @Test
    void testEnglish() {

        GoalDetails result = extractor.extract(
            "I want to save 120000 EGP for a car in 2 years."
        );

        System.out.println("English: " + result);

        assertNotNull(result.goalName());
        assertAmount("120000", result.targetAmount());
        assertEquals("EGP", result.currency());
        assertEquals(24, result.durationMonths());
    }

    // Test 2: Egyptian Arabic
    @Test
    void testArabic() {

        GoalDetails result = extractor.extract(
            "عايز أحوش ٦٠ ألف جنيه في سنة عشان أشتري لابتوب"
        );

        System.out.println("Arabic: " + result);

        assertNotNull(result.goalName());
        assertAmount("60000", result.targetAmount());
        assertEquals("EGP", result.currency());
        assertEquals(12, result.durationMonths());
    }

    // Test 3: Franco-Arabic
    @Test
    void testFranco() {

        GoalDetails result = extractor.extract(
            "3ayez a7awesh 50000 EGP fi 6 months 3ashan laptop"
        );

        System.out.println("Franco: " + result);

        assertNotNull(result.goalName());
        assertAmount("50000", result.targetAmount());
        assertEquals("EGP", result.currency());
        assertEquals(6, result.durationMonths());
    }

    // Test 4: Mixed language and abbreviated amount
    @Test
    void testMixedLanguage() {

        GoalDetails result = extractor.extract(
            "I want to save 50k جنيه for a laptop خلال سنة"
        );

        System.out.println("Mixed: " + result);

        assertNotNull(result.goalName());
        assertAmount("50000", result.targetAmount());
        assertEquals("EGP", result.currency());
        assertEquals(12, result.durationMonths());
    }

    // Test 5: Missing information
    @Test
    void testMissingInformation() {

        GoalDetails result = extractor.extract(
            "I want to buy a car."
        );

        System.out.println("Incomplete: " + result);

        assertNotNull(result.goalName());
        assertNull(result.targetAmount());
        assertNull(result.currency());
        assertNull(result.durationMonths());
    }

    // Test 6: Missing duration
    @Test
    void testMissingDuration() {

        GoalDetails result = extractor.extract(
            "I want to save 200000 EGP for a car."
        );

        System.out.println("Missing duration: " + result);

        assertNotNull(result.goalName());
        assertAmount("200000", result.targetAmount());
        assertEquals("EGP", result.currency());
        assertNull(result.durationMonths());
    }

    // Helper method for comparing monetary amounts
    private void assertAmount(
        String expected,
        BigDecimal actual
    ) {
        assertNotNull(actual);

        assertEquals(
            0,
            new BigDecimal(expected).compareTo(actual)
        );
    }
}