
package com.bank.banking_system.controller;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.service.AccountService;
import com.bank.banking_system.service.TransactionExecutionService;
import com.bank.banking_system.service.AccountAccessService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.math.BigDecimal;
import java.util.Map;

// import com.bank.banking_system.service.TransactionExecutionService;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final AccountAccessService accountAccessService;
    private final TransactionExecutionService executionService;

    public AccountController(
        AccountService accountService,
        AccountAccessService accountAccessService,
        TransactionExecutionService executionService) {

    this.accountService = accountService;
    this.accountAccessService = accountAccessService;
    this.executionService = executionService;
}

    // Check whether the logged-in user is an admin
    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    // Admin: view all accounts
    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    // Customer: view their own accounts
    @GetMapping("/my")
    public List<Account> getMyAccounts(Authentication authentication) {

        Long customerId = accountAccessService.getCustomerId(
                authentication.getName());

        return accountService.getAccountsByCustomer(customerId);
    }

    // Admin: view accounts belonging to any customer
    @GetMapping("/customer/{customerId}")
    public List<Account> getAccountsByCustomer(
            @PathVariable Long customerId) {

        return accountService.getAccountsByCustomer(customerId);
    }

    // View an account only if it belongs to the logged-in customer
    @GetMapping("/{id}")
    public Account getAccountById(
            @PathVariable Long id,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            accountAccessService.verifyOwnership(
                    id, authentication.getName());
        }

        return accountService.getAccountById(id);
    }
    
    @PutMapping("/{id}/status")
    public Account updateStatus(
        @PathVariable Long id,
        @RequestBody Map<String, String> request,
        Authentication authentication) {
        if (!isAdmin(authentication)) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Admin access required"
                );
        }

        return accountService.updateAccountStatus(
                id,
                request.get("status")
        );
    }
    // Deposit
    @PostMapping("/{id}/deposit")
    public String deposit(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            accountAccessService.verifyOwnership(
                    id, authentication.getName());
        }

        String transactionId = request.get("transactionId").toString();

        BigDecimal amount = new BigDecimal(
                request.get("amount").toString());

        return executionService.execute(() -> {
            accountService.deposit(id, amount, transactionId);
            return "Deposit successful!";
        });
    }

    // Withdraw
    @PostMapping("/{id}/withdraw")
    public String withdraw(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        if (!isAdmin(authentication)) {
            accountAccessService.verifyOwnership(
                    id, authentication.getName());
        }

        String transactionId = request.get("transactionId").toString();

        BigDecimal amount = new BigDecimal(
                request.get("amount").toString());

        return executionService.execute(() -> {
            accountService.withdraw(id, amount, transactionId);
            return "Withdrawal successful!";
        });
    }

    // Admin: create an account for a customer
    @PostMapping("/create")
    public Account createAccount(
            @RequestBody Map<String, Object> request) {

        Long customerId = Long.valueOf(
                request.get("customerId").toString());

        String accountType = request.get("accountType").toString();

        BigDecimal initialBalance =
                request.get("initialBalance") == null
                        ? BigDecimal.ZERO
                        : new BigDecimal(
                                request.get("initialBalance").toString());

        return accountService.createAccount(
                customerId, accountType, initialBalance);
    }

    // Transfer: customer must own the sender account
    @PostMapping("/transfer")
    public String transfer(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {

        String transactionId = request.get("transactionId").toString();

        Long senderId = Long.valueOf(
                request.get("senderId").toString());

        BigDecimal amount = new BigDecimal(
                request.get("amount").toString());

        if (!isAdmin(authentication)) {
            accountAccessService.verifyOwnership(
                    senderId, authentication.getName());
        }

        String receiverAccountNumber =
                request.get("receiverAccountNumber") == null
                        ? null
                        : request.get("receiverAccountNumber").toString();

        Long receiverId =
                accountService.getAccountIdByAccountNumber(
                        receiverAccountNumber);

        return executionService.execute(() -> {
                accountService.transfer(
                        senderId,
                        receiverId,
                        amount,
                        transactionId
                );
                return "Transfer successful to account "
                        + receiverAccountNumber.trim();
        });
    }
}
