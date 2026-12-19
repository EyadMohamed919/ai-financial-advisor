package com.aifinancialadvisor.goal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GoalRepository
    extends JpaRepository<Goal, String> {

    // Retrieve goals belonging to a particular user
    List<Goal> findByUserId(String userId);

    // Retrieve a specific goal belonging to a particular user
    Optional<Goal> findByIdAndUserId(
        String id,
        String userId
    );
}