
package com.bank.banking_system;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.CustomerRepository;
import com.bank.banking_system.repository.TransactionRepository;
import com.bank.banking_system.service.AccountService;
import com.bank.banking_system.service.FailedTransactionService;
import com.bank.banking_system.service.TransactionAuditService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class IdempotencyTest {

    private AccountRepository accountRepository;
    private CustomerRepository customerRepository;
    private TransactionRepository transactionRepository;
    private TransactionAuditService auditService;
    private FailedTransactionService failedTransactionService;
    private TransactionTemplate transactionTemplate;

    private AccountService accountService;
    private Account account;

    @BeforeEach
    void setUp() {

        accountRepository = mock(AccountRepository.class);
        customerRepository = mock(CustomerRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        auditService = mock(TransactionAuditService.class);
        failedTransactionService = mock(FailedTransactionService.class);
        transactionTemplate = mock(TransactionTemplate.class);

        accountService = new AccountService(
                accountRepository,
                customerRepository,
                transactionRepository,
                auditService,
                failedTransactionService,
                transactionTemplate
        );

        account = new Account();
        account.setBalance(new BigDecimal("7500.00"));
        account.setStatus("ACTIVE");

        when(accountRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(account));

        // Simulate transaction execution without a real database.
        doAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(new SimpleTransactionStatus());
        }).when(transactionTemplate)
          .execute(any(TransactionCallback.class));
    }

    @Test
    void duplicateTransactionShouldNotDepositTwice() {

        String transactionId = "TEST-IDEMPOTENCY-001";

        // First request: ID does not exist.
        // Second request: ID already exists.
        when(transactionRepository.existsById(transactionId))
                .thenReturn(false, true);

        // First deposit
        accountService.deposit(
                1L,
                new BigDecimal("100"),
                transactionId
        );

        assertEquals(
                0,
                account.getBalance().compareTo(new BigDecimal("7600.00"))
        );

        // Second deposit with the same ID must fail.
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.deposit(
                        1L,
                        new BigDecimal("100"),
                        transactionId
                )
        );

        assertEquals(
                HttpStatus.CONFLICT,
                exception.getStatusCode()
        );

        // Balance must not increase again.
        assertEquals(
                0,
                account.getBalance().compareTo(new BigDecimal("7600.00"))
        );

        // Transaction must be saved only once.
        verify(transactionRepository, times(1))
                .saveAndFlush(any(BankTransaction.class));
    }

    @Test
    void transferShouldDebitSenderAndCreditReceiver() {
        Account receiver = new Account();
        receiver.setBalance(new BigDecimal("100.00"));
        receiver.setStatus("ACTIVE");

        when(accountRepository.findByIdForUpdate(2L))
                .thenReturn(Optional.of(receiver));

        accountService.transfer(
                1L,
                2L,
                new BigDecimal("50.00"),
                "TEST-TRANSFER-001");

        assertEquals(
                0,
                account.getBalance().compareTo(new BigDecimal("7450.00")));
        assertEquals(
                0,
                receiver.getBalance().compareTo(new BigDecimal("150.00")));

        verify(transactionRepository, times(1))
                .saveAndFlush(any(BankTransaction.class));
    }
}
