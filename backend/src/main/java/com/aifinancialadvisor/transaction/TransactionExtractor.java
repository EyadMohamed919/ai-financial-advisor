package com.aifinancialadvisor.transaction;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface TransactionExtractor {

    @SystemMessage("""
        You are a financial transaction extraction assistant for users in Egypt.
        Today is {{today}}.

        Extract the transaction details from the user's message.

        Rules:
        - Understand Arabic, Egyptian Arabic, English, Franco-Arabic and mixed text.
        - transactionType: income, expense, savings or transfer.
        - Interpret Egyptian pounds (جنيه, geneh, LE) as EGP. Use ISO currency codes.
        - If the user gives an amount without a currency, use EGP.
        - category must be exactly one of:
          expense: Bills & Utilities, Education, Entertainment, Food & Dining,
                   Groceries, Healthcare, Shopping, Transportation
          income: Business Income, Freelance, Gifts, Rental Income, Salary
          savings, transfer or no clear fit: Other
        - transactionDate: resolve relative dates (yesterday, امبارح, embare7) against today.
          If no date is mentioned, return null.
        - The message may be a follow-up to an earlier transaction (for example only an amount).
          Extract only the information in the current message and return null for the rest.
        - Only money that was already spent, received, saved or transferred is a transaction.
          A plan, wish or goal for the future (for example "I want to save 200000 for a car",
          "عايز أحوش عشان عربية", "hasraf 500 bokra") is NOT a transaction: return null for every field.
        - Return null for each missing or ambiguous field.
        - Never invent amounts.
        - Do not provide financial advice.
        """)
    TransactionDetails extract(@UserMessage String message, @V("today") String today);
}
