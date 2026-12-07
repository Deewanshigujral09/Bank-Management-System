package com.bank.banking_system;

import com.bank.banking_system.dto.AccountIdentity;
import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.TransactionRepository;
import com.bank.banking_system.service.TransactionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceQueryTest {

    private TransactionRepository transactionRepository;
    private AccountRepository accountRepository;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionRepository = mock(TransactionRepository.class);
        accountRepository = mock(AccountRepository.class);
        transactionService = new TransactionService(
                transactionRepository,
                accountRepository);
    }

    @Test
    void dateFilterQueriesRepositoryWithRequestedRange() {
        LocalDateTime start = LocalDateTime.of(2026, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 1, 31, 23, 59);
        when(transactionRepository
                .findByCreatedAtBetweenOrderByCreatedAtDesc(start, end))
                .thenReturn(List.of());

        assertTrue(transactionService
                .getTransactionsBetweenDates(start, end)
                .isEmpty());

        verify(transactionRepository)
                .findByCreatedAtBetweenOrderByCreatedAtDesc(start, end);
        verifyNoInteractions(accountRepository);
    }

    @Test
    void paginationReturnsPageMetadataAndSortsNewestFirst() {
        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId("PAGE-001");
        transaction.setTransactionType("DEPOSIT");
        transaction.setStatus("SUCCESS");
        transaction.setDestinationAccountId(7L);
        when(accountRepository.findAccountIdentitiesByAccountIdIn(any()))
                .thenReturn(List.of(
                        new AccountIdentity(7L, "BANK-0007", "Test Customer")));
        when(transactionRepository.findAll(any(Pageable.class)))
                .thenAnswer(invocation -> new PageImpl<>(
                        List.of(transaction),
                        invocation.getArgument(0),
                        3));

        Page<?> result = transactionService.getTransactionsPage(1, 2);

        assertEquals(1, result.getNumber());
        assertEquals(2, result.getSize());
        assertEquals(3, result.getTotalElements());
        assertEquals(1, result.getContent().size());

        Pageable requestedPage = result.getPageable();
        Sort.Order createdAtOrder = requestedPage.getSort()
                .getOrderFor("createdAt");
        assertNotNull(createdAtOrder);
        assertEquals(Sort.Direction.DESC, createdAtOrder.getDirection());
        verify(accountRepository).findAccountIdentitiesByAccountIdIn(any());
    }

    @Test
    void saveTransactionReturnsRepositoryResult() {
        BankTransaction transaction = new BankTransaction();
        transaction.setTransactionId("SAVE-001");
        when(transactionRepository.save(transaction)).thenReturn(transaction);

        assertSame(transaction, transactionService.saveTransaction(transaction));

        verify(transactionRepository).save(transaction);
    }
}
