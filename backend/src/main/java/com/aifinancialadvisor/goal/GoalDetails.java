package com.aifinancialadvisor.goal;

import java.math.BigDecimal;

public record GoalDetails( // record is a simple way to define a class whose main purpose is holding data
    String goalName,
    BigDecimal targetAmount,
    String currency,
    Integer durationMonths
) {
}
