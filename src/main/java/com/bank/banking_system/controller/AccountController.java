
package com.bank.banking_system.controller;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.service.AccountService;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/customer/{customerId}")
    public List<Account> getAccountsByCustomer(
            @PathVariable Long customerId) {
        return accountService.getAccountsByCustomer(customerId);
    }

    @GetMapping("/{id}")
    public Account getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id);
    }

    @PostMapping("/{id}/deposit")
    public Account deposit(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        String transactionId = request.get("transactionId").toString();
        BigDecimal amount = new BigDecimal(
                request.get("amount").toString());

        return accountService.deposit(id, amount, transactionId);
    }

    @PostMapping("/{id}/withdraw")
    public Account withdraw(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {

        String transactionId = request.get("transactionId").toString();
        BigDecimal amount = new BigDecimal(
                request.get("amount").toString());

        return accountService.withdraw(id, amount, transactionId);
    }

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

    @PostMapping("/transfer")
    public String transfer(@RequestBody Map<String, Object> request) {

        String transactionId = request.get("transactionId").toString();

        Long senderId = Long.valueOf(
                request.get("senderId").toString());

        Long receiverId = Long.valueOf(
                request.get("receiverId").toString());

        BigDecimal amount = new BigDecimal(
                request.get("amount").toString());

        accountService.transfer(
                senderId, receiverId, amount, transactionId);

        return "Transfer successful!";
    }
}
