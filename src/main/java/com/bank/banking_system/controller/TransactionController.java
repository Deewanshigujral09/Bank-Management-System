
package com.bank.banking_system.controller;

import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.service.TransactionService;
import com.bank.banking_system.service.AccountAccessService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "http://localhost:5173")
public class TransactionController {

    private final TransactionService transactionService;
    private final AccountAccessService accountAccessService;

    public TransactionController(
            TransactionService transactionService,
            AccountAccessService accountAccessService) {
        this.transactionService = transactionService;
        this.accountAccessService = accountAccessService;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private void requireAdmin(Authentication authentication) {
        if (!isAdmin(authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only admin can access this information");
        }
    }

    // Admin: Get all transactions
    @GetMapping
    public List<BankTransaction> getAllTransactions(
            Authentication authentication) {
        requireAdmin(authentication);
        return transactionService.getAllTransactions();
    }

    // Customer: Get own account transaction history
    // Admin: Can access any account history
    @GetMapping("/account/{accountId}")
    public List<BankTransaction> getAccountTransactions(
            @PathVariable Long accountId,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            accountAccessService.verifyOwnership(
                    accountId, authentication.getName());
        }

        return transactionService.getAccountTransactions(accountId);
    }

    // Admin only
    @GetMapping("/{transactionId}")
    public BankTransaction getTransactionById(
            @PathVariable String transactionId,
            Authentication authentication) {
        requireAdmin(authentication);
        return transactionService.getTransactionById(transactionId);
    }

    // Admin only
    @GetMapping("/type/{type}")
    public List<BankTransaction> getTransactionsByType(
            @PathVariable String type,
            Authentication authentication) {
        requireAdmin(authentication);
        return transactionService.getTransactionsByType(type);
    }

    // Admin only
    @GetMapping("/status/{status}")
    public List<BankTransaction> getTransactionsByStatus(
            @PathVariable String status,
            Authentication authentication) {
        requireAdmin(authentication);
        return transactionService.getTransactionsByStatus(status);
    }

    // Admin only
    @GetMapping("/filter")
    public List<BankTransaction> getTransactionsByTypeAndStatus(
            @RequestParam String type,
            @RequestParam String status,
            Authentication authentication) {
        requireAdmin(authentication);
        return transactionService.getTransactionsByTypeAndStatus(
                type, status);
    }

    // Admin only
    @GetMapping("/date-range")
    public List<BankTransaction> getTransactionsBetweenDates(
            @RequestParam String startDate,
            @RequestParam String endDate,
            Authentication authentication) {

        requireAdmin(authentication);

        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);

            if (end.isBefore(start)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "End date cannot be before start date"
                );
            }

            LocalDateTime startDateTime = start.atStartOfDay();

            // Include the complete end date
            LocalDateTime endDateTime = end.plusDays(1)
                    .atStartOfDay()
                    .minusNanos(1);

            return transactionService.getTransactionsBetweenDates(
                    startDateTime,
                    endDateTime
            );

        } catch (DateTimeParseException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid date format. Use YYYY-MM-DD"
            );
        }
    }


    // Admin only
    @GetMapping("/page")
    public org.springframework.data.domain.Page<BankTransaction>
            getTransactionsPage(
                    @RequestParam(defaultValue = "0") int page,
                    @RequestParam(defaultValue = "5") int size,
                    Authentication authentication) {

        requireAdmin(authentication);
        return transactionService.getTransactionsPage(page, size);
    }
}
