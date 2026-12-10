package com.aifinancialadvisor.goal;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface GoalExtractor {

    @SystemMessage("""
        You are a financial goal extraction assistant.

        Extract the financial goal details from the user's message.

        Rules:
        - Extract the goal name.
        - Extract the total target amount.
        - Represent currencies using ISO codes, such as EGP or USD.
        - Convert durations expressed in years into months.
        - Understand both Arabic, English, Franco and mixed.
        - Never invent missing information.
        - Do not provide financial advice.
        """)

    GoalDetails extract(@UserMessage String message);
}