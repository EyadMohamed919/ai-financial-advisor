package com.aifinancialadvisor.goal;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "goals")
public class Goal {

    @Id
    @Column(length = 36, nullable = false)
    private String id;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "goal_name", nullable = false)
    private String goalName;

    @Column(name = "target_amount",
            precision = 19, scale = 4, nullable = false)
    private BigDecimal targetAmount;

    @Column(length = 3, nullable = false)
    private String currency;

    @Column(name = "duration_months", nullable = false)
    private Integer durationMonths;

    @Column(name = "saved_amount",
            precision = 19, scale = 4, nullable = false)
    private BigDecimal savedAmount;

    @Column(name = "monthly_savings",
            precision = 19, scale = 4, nullable = false)
    private BigDecimal monthlySavings;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    // Required by JPA
    protected Goal() {
    }

    public Goal(
        String userId,
        GoalDetails details,
        BigDecimal savedAmount,
        BigDecimal monthlySavings
    ) {

        this.id = UUID.randomUUID().toString();
        this.userId = userId;
        this.goalName = details.goalName();
        this.targetAmount = details.targetAmount();
        this.currency = details.currency();
        this.durationMonths = details.durationMonths();
        this.savedAmount = savedAmount;
        this.monthlySavings = monthlySavings;

        this.status = savedAmount.compareTo(targetAmount) >= 0
            ? "COMPLETED"
            : "ACTIVE";

        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getGoalName() {
        return goalName;
    }

    public BigDecimal getTargetAmount() {
        return targetAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public BigDecimal getSavedAmount() {
        return savedAmount;
    }

    public BigDecimal getMonthlySavings() {
        return monthlySavings;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}