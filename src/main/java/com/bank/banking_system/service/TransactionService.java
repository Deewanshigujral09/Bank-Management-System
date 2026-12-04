
package com.bank.banking_system.service;

import com.bank.banking_system.dto.AccountIdentity;
import com.bank.banking_system.dto.TransactionView;
import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.TransactionRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    // Save a transaction
    public BankTransaction saveTransaction(BankTransaction transaction) {
        return transactionRepository.save(transaction);
    }

    // Get all transactions
    public List<TransactionView> getAllTransactions() {
        return toViews(transactionRepository.findAll());
    }

    // Get transaction history of a particular account
    public List<TransactionView> getAccountTransactions(Long accountId) {
        return toViews(
                transactionRepository
                        .findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
                                accountId, accountId));
    }

    // Get one transaction using its transaction ID
    public TransactionView getTransactionById(String transactionId) {
        BankTransaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Transaction not found: " + transactionId));
        return toViews(List.of(transaction)).get(0);
    }

    // Filter transactions by type
    public List<TransactionView> getTransactionsByType(String type) {
        return toViews(transactionRepository
                .findByTransactionTypeOrderByCreatedAtDesc(type.toUpperCase()));
    }

    // Filter transactions by status
    public List<TransactionView> getTransactionsByStatus(String status) {
        return toViews(transactionRepository
                .findByStatusOrderByCreatedAtDesc(status.toUpperCase()));
    }

    // Filter transactions by both type and status
    public List<TransactionView> getTransactionsByTypeAndStatus(
            String type, String status) {

        return toViews(transactionRepository
                .findByTransactionTypeAndStatusOrderByCreatedAtDesc(
                        type.toUpperCase(),
                        status.toUpperCase()));
    }

    // Get transactions between two dates
    public List<TransactionView> getTransactionsBetweenDates(
            LocalDateTime startDate,
            LocalDateTime endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Both dates are required.");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        return toViews(transactionRepository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(
                        startDate, endDate));
    }

    // Get transactions with pagination
    public Page<TransactionView> getTransactionsPage(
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

        Page<BankTransaction> transactions =
                transactionRepository.findAll(pageable);
        return new PageImpl<>(
                toViews(transactions.getContent()),
                transactions.getPageable(),
                transactions.getTotalElements());
    }

    private List<TransactionView> toViews(
            List<BankTransaction> transactions) {

        if (transactions.isEmpty()) {
            return List.of();
        }

        Set<Long> accountIds = new HashSet<>();
        for (BankTransaction transaction : transactions) {
            if (transaction.getSourceAccountId() != null) {
                accountIds.add(transaction.getSourceAccountId());
            }
            if (transaction.getDestinationAccountId() != null) {
                accountIds.add(transaction.getDestinationAccountId());
            }
        }

        Map<Long, AccountIdentity> accountIdentities = accountIds.isEmpty()
                ? Map.of()
                : accountRepository
                        .findAccountIdentitiesByAccountIdIn(accountIds)
                        .stream()
                        .collect(Collectors.toMap(
                                AccountIdentity::accountId,
                                Function.identity()));

        return transactions.stream()
                .map(transaction -> toView(transaction, accountIdentities))
                .toList();
    }

    private TransactionView toView(
            BankTransaction transaction,
            Map<Long, AccountIdentity> accountIdentities) {

        AccountIdentity source =
                accountIdentities.get(transaction.getSourceAccountId());
        AccountIdentity destination =
                accountIdentities.get(transaction.getDestinationAccountId());

        return new TransactionView(
                transaction.getTransactionId(),
                transaction.getTransactionType(),
                source == null ? null : source.customerName(),
                source == null ? null : source.accountNumber(),
                destination == null ? null : destination.customerName(),
                destination == null ? null : destination.accountNumber(),
                transaction.getAmount(),
                transaction.getStatus(),
                transaction.getFailureReason(),
                transaction.getChannel(),
                transaction.getCreatedAt(),
                transaction.getProcessedAt());
    }

}
