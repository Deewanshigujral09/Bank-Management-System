package com.bank.banking_system;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.entity.Customer;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.CustomerRepository;
import com.bank.banking_system.repository.TransactionRepository;
import com.bank.banking_system.service.AccountService;
import com.bank.banking_system.service.FailedTransactionService;
import com.bank.banking_system.service.TransactionAuditService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class AccountServiceValidationTest {

    private AccountRepository accountRepository;
    private CustomerRepository customerRepository;
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountRepository = mock(AccountRepository.class);
        customerRepository = mock(CustomerRepository.class);
        accountService = new AccountService(
                accountRepository,
                customerRepository,
                mock(TransactionRepository.class),
                mock(TransactionAuditService.class),
                mock(FailedTransactionService.class),
                mock(TransactionTemplate.class));
    }

    @Test
    void createAccountRejectsMissingCustomerId() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.createAccount(
                        null, "SAVINGS", BigDecimal.ZERO));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(accountRepository, customerRepository);
    }

    @Test
    void createAccountRejectsMissingOrBlankAccountType() {
        ResponseStatusException missingType = assertThrows(
                ResponseStatusException.class,
                () -> accountService.createAccount(
                        1L, null, BigDecimal.ZERO));
        ResponseStatusException blankType = assertThrows(
                ResponseStatusException.class,
                () -> accountService.createAccount(
                        1L, "  ", BigDecimal.ZERO));

        assertEquals(HttpStatus.BAD_REQUEST, missingType.getStatusCode());
        assertEquals(HttpStatus.BAD_REQUEST, blankType.getStatusCode());
        verifyNoInteractions(accountRepository, customerRepository);
    }

    @Test
    void createAccountRejectsNegativeInitialBalance() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.createAccount(
                        1L, "SAVINGS", new BigDecimal("-0.01")));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(accountRepository, customerRepository);
    }

    @Test
    void createAccountReturnsNotFoundWhenCustomerDoesNotExist() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> accountService.createAccount(
                        99L, "SAVINGS", BigDecimal.ZERO));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void createAccountNormalizesTypeAndUsesZeroForMissingBalance() {
        Customer customer = new Customer();
        Account savedAccount = new Account();
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(accountRepository.existsByAccountNumber(anyString()))
                .thenReturn(false);
        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Account result = accountService.createAccount(
                1L, "savings", null);

        assertEquals("SAVINGS", result.getAccountType());
        assertEquals(0, result.getBalance().compareTo(BigDecimal.ZERO));
        assertEquals("ACTIVE", result.getStatus());
        assertTrue(result.getAccountNumber().startsWith("BANK"));
        assertSame(customer, result.getCustomer());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void getAccountIdByAccountNumberTrimsAndNormalizesNumber() {
        Account account = mock(Account.class);
        when(account.getAccountId()).thenReturn(42L);
        when(accountRepository.findByAccountNumber("BANKABC123"))
                .thenReturn(Optional.of(account));

        Long result = accountService.getAccountIdByAccountNumber(
                "  bankabc123  ");

        assertEquals(42L, result);
        verify(accountRepository).findByAccountNumber("BANKABC123");
    }
}
