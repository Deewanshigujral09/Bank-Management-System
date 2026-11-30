
package com.bank.banking_system.controller;

import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.service.TransactionService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:5173")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Get all transactions
    @GetMapping
    public List<BankTransaction> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    // Get transaction history of an account
    @GetMapping("/account/{accountId}")
    public List<BankTransaction> getAccountTransactions(
            @PathVariable Long accountId) {
        return transactionService.getAccountTransactions(accountId);
    }

    // Get one transaction by transaction ID
    @GetMapping("/{transactionId}")
    public BankTransaction getTransactionById(
            @PathVariable String transactionId) {
        return transactionService.getTransactionById(transactionId);
    }

    // Filter transactions by type
    @GetMapping("/type/{type}")
    public List<BankTransaction> getTransactionsByType(
            @PathVariable String type) {
        return transactionService.getTransactionsByType(type);
    }

    // Filter transactions by status
    @GetMapping("/status/{status}")
    public List<BankTransaction> getTransactionsByStatus(
            @PathVariable String status) {
        return transactionService.getTransactionsByStatus(status);
    }

    // Filter transactions by both type and status
    @GetMapping("/filter")
    public List<BankTransaction> getTransactionsByTypeAndStatus(
            @RequestParam String type,
            @RequestParam String status) {
        return transactionService.getTransactionsByTypeAndStatus(
                type, status);
    }

    // Get transactions between two dates
    @GetMapping("/date-range")
    public List<BankTransaction> getTransactionsBetweenDates(
            @RequestParam String startDate,
            @RequestParam String endDate) {

        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);

        return transactionService.getTransactionsBetweenDates(
                start, end);
    }

    // Get transactions with pagination
    @GetMapping("/page")
    public org.springframework.data.domain.Page<BankTransaction> getTransactionsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return transactionService.getTransactionsPage(page, size);
    }

}
