package com.bank.banking_system;

import com.bank.banking_system.dto.AccountIdentity;
import com.bank.banking_system.dto.TransactionView;
import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.TransactionRepository;
import com.bank.banking_system.service.TransactionService;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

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
}
