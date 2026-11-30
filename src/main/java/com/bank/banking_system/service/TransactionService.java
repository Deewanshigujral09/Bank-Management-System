
package com.bank.banking_system.service;

import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.repository.TransactionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // Save a transaction
    public BankTransaction saveTransaction(BankTransaction transaction) {
        return transactionRepository.save(transaction);
    }

    // Get all transactions
    public List<BankTransaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    // Get transaction history of a particular account
    public List<BankTransaction> getAccountTransactions(Long accountId) {
        return transactionRepository
                .findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
                        accountId, accountId);
    }

    // Get one transaction using its transaction ID
    public BankTransaction getTransactionById(String transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found: " + transactionId));
    }

    // Filter transactions by type
    public List<BankTransaction> getTransactionsByType(String type) {
        return transactionRepository
                .findByTransactionTypeOrderByCreatedAtDesc(type.toUpperCase());
    }

    // Filter transactions by status
    public List<BankTransaction> getTransactionsByStatus(String status) {
        return transactionRepository
                .findByStatusOrderByCreatedAtDesc(status.toUpperCase());
    }

    // Filter transactions by both type and status
    public List<BankTransaction> getTransactionsByTypeAndStatus(
            String type, String status) {

        return transactionRepository
                .findByTransactionTypeAndStatusOrderByCreatedAtDesc(
                        type.toUpperCase(),
                        status.toUpperCase());
    }

    // Get transactions between two dates
    public List<BankTransaction> getTransactionsBetweenDates(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Both dates are required.");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        return transactionRepository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(
                        startDate, endDate);
    }

    // Get transactions with pagination
    public Page<BankTransaction> getTransactionsPage(
            int page,
            int size) {

        if (page < 0 || size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be 0 or greater and size must be between 1 and 100.");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt"));

        return transactionRepository.findAll(pageable);
    }

}
