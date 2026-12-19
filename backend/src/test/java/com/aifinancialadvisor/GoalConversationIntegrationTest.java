package com.aifinancialadvisor;

import com.aifinancialadvisor.config.AiConfig;
import com.aifinancialadvisor.goal.*;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GoalConversationIntegrationTest {

    private static GoalProcessor processor;

    // Initialize the real AI model and goal processor
    @BeforeAll
    static void setup() {

        AiConfig config = new AiConfig();

        GoalExtractor extractor =
            config.goalExtractor(config.chatModel());

        GoalService service = new GoalService();

        processor = new GoalProcessor(
            extractor,
            service
        );
    }

    // Test a complete conversation using the real LLM
    @Test
    void testRealConversation() {

        // Turn 1: User introduces their goal
        GoalResult first = processor.process(
            "I want to buy a car."
        );

        System.out.println("Turn 1: " + first);

        assertEquals(
            GoalStatus.INCOMPLETE,
            first.status()
        );

        assertNotNull(first.goal().goalName());
        assertNull(first.goal().targetAmount());
        assertNull(first.goal().durationMonths());

        // Turn 2: User provides the amount
        GoalResult second = processor.process(
            "200000 EGP",
            first.goal()
        );

        System.out.println("Turn 2: " + second);

        assertEquals(
            GoalStatus.INCOMPLETE,
            second.status()
        );

        assertEquals(
            first.goal().goalName(),
            second.goal().goalName()
        );

        assertEquals(
            0,
            new BigDecimal("200000")
                .compareTo(second.goal().targetAmount())
        );

        assertEquals("EGP", second.goal().currency());
        assertNull(second.goal().durationMonths());

        // Turn 3: User provides the duration
        GoalResult third = processor.process(
            "2 years",
            second.goal()
        );

        System.out.println("Turn 3: " + third);

        assertEquals(
            GoalStatus.VALID,
            third.status()
        );

        assertEquals(
            first.goal().goalName(),
            third.goal().goalName()
        );

        assertEquals(24, third.goal().durationMonths());

        assertEquals(
            new BigDecimal("8333.34"),
            third.monthlySavings()
        );

        // Turn 4: User corrects their target amount
        GoalResult fourth = processor.process(
            "Actually, make the target amount 300000 EGP.",
            third.goal()
        );

        System.out.println("Turn 4: " + fourth);

        assertEquals(
            GoalStatus.VALID,
            fourth.status()
        );

        assertEquals(
            third.goal().goalName(),
            fourth.goal().goalName()
        );

        assertEquals(24, fourth.goal().durationMonths());

        assertEquals(
            new BigDecimal("12500.00"),
            fourth.monthlySavings()
        );
    }
}