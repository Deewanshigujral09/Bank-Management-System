package com.bank.banking_system;

import com.bank.banking_system.dto.AccountIdentity;
import com.bank.banking_system.dto.TransactionView;
import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.TransactionRepository;
import com.bank.banking_system.service.TransactionService;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

class TransactionDisplayTest {

    @Test
    void incomingTransferHistoryIncludesBothAccountOwnersAndNumbers() {
        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);
        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId("TRANSFER-001");
        transaction.setSourceAccountId(100L);
        transaction.setDestinationAccountId(200L);
        transaction.setTransactionType("TRANSFER");

        when(transactionRepository
                .findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
                        200L, 200L))
                .thenReturn(List.of(transaction));
        when(accountRepository.findAccountIdentitiesByAccountIdIn(
                anyCollection()))
                .thenReturn(List.of(
                        new AccountIdentity(100L, "BANK-SENDER", "Rachna"),
                        new AccountIdentity(200L, "BANK-RECEIVER", "M")));

        TransactionService service = new TransactionService(
                transactionRepository,
                accountRepository);

        List<TransactionView> history = service.getAccountTransactions(200L);

        assertEquals(1, history.size());
        assertEquals("Rachna", history.get(0).sourceCustomerName());
        assertEquals("BANK-SENDER", history.get(0).sourceAccountNumber());
        assertEquals("M", history.get(0).destinationCustomerName());
        assertEquals("BANK-RECEIVER", history.get(0).destinationAccountNumber());
    }

    @Test
    void emptyAccountHistoryReturnsEmptyListWithoutLookingUpAccounts() {
        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);
        when(transactionRepository
                .findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
                        200L, 200L))
                .thenReturn(List.of());

        TransactionService service = new TransactionService(
                transactionRepository,
                accountRepository);

        assertTrue(service.getAccountTransactions(200L).isEmpty());
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transactionWithMissingAccountIdentityHasNullOwnerDetails() {
        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);
        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId("DEPOSIT-001");
        transaction.setDestinationAccountId(200L);
        transaction.setTransactionType("DEPOSIT");
        when(transactionRepository.findById("DEPOSIT-001"))
                .thenReturn(Optional.of(transaction));
        when(accountRepository.findAccountIdentitiesByAccountIdIn(anyCollection()))
                .thenReturn(List.of());

        TransactionService service = new TransactionService(
                transactionRepository,
                accountRepository);

        TransactionView view = service.getTransactionById("DEPOSIT-001");

        assertNull(view.sourceCustomerName());
        assertNull(view.sourceAccountNumber());
        assertNull(view.destinationCustomerName());
        assertNull(view.destinationAccountNumber());
    }

    @Test
    void missingTransactionReturnsNotFound() {
        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);
        when(transactionRepository.findById("MISSING"))
                .thenReturn(Optional.empty());

        TransactionService service = new TransactionService(
                transactionRepository,
                accountRepository);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getTransactionById("MISSING"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verifyNoInteractions(accountRepository);
    }

    @Test
    void transactionTypeAndStatusFiltersNormalizeValues() {
        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);
        AccountRepository accountRepository = mock(AccountRepository.class);
        when(transactionRepository
                .findByTransactionTypeOrderByCreatedAtDesc("TRANSFER"))
                .thenReturn(List.of());
        when(transactionRepository
                .findByStatusOrderByCreatedAtDesc("SUCCESS"))
                .thenReturn(List.of());
        when(transactionRepository
                .findByTransactionTypeAndStatusOrderByCreatedAtDesc(
                        "TRANSFER", "SUCCESS"))
                .thenReturn(List.of());

        TransactionService service = new TransactionService(
                transactionRepository,
                accountRepository);

        service.getTransactionsByType("transfer");
        service.getTransactionsByStatus("success");
        service.getTransactionsByTypeAndStatus("transfer", "success");

        verify(transactionRepository)
                .findByTransactionTypeOrderByCreatedAtDesc("TRANSFER");
        verify(transactionRepository)
                .findByStatusOrderByCreatedAtDesc("SUCCESS");
        verify(transactionRepository)
                .findByTransactionTypeAndStatusOrderByCreatedAtDesc(
                        "TRANSFER", "SUCCESS");
    }

    @Test
    void dateFilterRejectsMissingOrReversedDates() {
        TransactionRepository transactionRepository =
                mock(TransactionRepository.class);
        TransactionService service = new TransactionService(
                transactionRepository,
                mock(AccountRepository.class));
        LocalDateTime start = LocalDateTime.of(2026, 1, 2, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 1, 0, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.getTransactionsBetweenDates(null, end));
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getTransactionsBetweenDates(start, null));
        assertThrows(
                IllegalArgumentException.class,
                () -> service.getTransactionsBetweenDates(start, end));

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void paginationRejectsInvalidPageAndSize() {
        TransactionService service = new TransactionService(
                mock(TransactionRepository.class),
                mock(AccountRepository.class));

        assertThrows(IllegalArgumentException.class,
                () -> service.getTransactionsPage(-1, 10));
        assertThrows(IllegalArgumentException.class,
                () -> service.getTransactionsPage(0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> service.getTransactionsPage(0, 101));
    }
}
