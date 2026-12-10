package com.aifinancialadvisor.transaction;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import dev.langchain4j.exception.LangChain4jException;

// Lets the transaction flow be tested with Postman; the chatbot calls TransactionWorkflowService directly.
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    public record ProcessRequest(String message, TransactionDetails draft) {
    }

    public record ConfirmRequest(String userId, TransactionDetails transaction, boolean confirmed) {
    }

    public record ErrorResponse(String error) {
    }

    private final TransactionWorkflowService workflowService;

    public TransactionController(TransactionWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping("/process")
    public TransactionWorkflowResult process(@RequestBody ProcessRequest request) {
        return workflowService.processMessage(request.message(), request.draft());
    }

    @PostMapping("/confirm")
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction confirm(@RequestBody ConfirmRequest request) {
        return workflowService.confirmTransaction(request.userId(), request.transaction(), request.confirmed());
    }

    @GetMapping("/user/{userId}")
    public List<Transaction> userTransactions(@PathVariable String userId) {
        return workflowService.getUserTransactions(userId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse badRequest(IllegalArgumentException e) {
        return new ErrorResponse(e.getMessage());
    }

    @ExceptionHandler(LangChain4jException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorResponse aiFailure(LangChain4jException e) {
        return new ErrorResponse("AI call failed: " + e.getMessage());
    }
}
