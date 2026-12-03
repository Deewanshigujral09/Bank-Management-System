
package com.bank.banking_system;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.service.AccountService;
import com.bank.banking_system.repository.AccountRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ConcurrencyTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void concurrentWithdrawalsShouldNotOverdrawAccount()
            throws Exception {

        // Create a separate test account with ₹10,000.
        Account account = accountService.createAccount(
                1L,
                "SAVINGS",
                new BigDecimal("10000"));

        Long accountId = account.getAccountId();

        // Two threads will try to withdraw simultaneously.
        ExecutorService executor = Executors.newFixedThreadPool(2);

        CountDownLatch startSignal = new CountDownLatch(1);

        try {

            Future<Boolean> withdrawal1 = executor.submit(() -> {
                startSignal.await();

                return attemptWithdrawal(
                        accountId,
                        new BigDecimal("7000"),
                        "C7-" + UUID.randomUUID());
            });

            Future<Boolean> withdrawal2 = executor.submit(() -> {
                startSignal.await();

                return attemptWithdrawal(
                        accountId,
                        new BigDecimal("5000"),
                        "C5-" + UUID.randomUUID());
            });

            // Release both threads at approximately the same time.
            startSignal.countDown();

            boolean firstSucceeded = withdrawal1.get();
            boolean secondSucceeded = withdrawal2.get();

            int successfulWithdrawals = 0;

            if (firstSucceeded) {
                successfulWithdrawals++;
            }

            if (secondSucceeded) {
                successfulWithdrawals++;
            }

            // Exactly one withdrawal must succeed.
            assertEquals(1, successfulWithdrawals);

            // Check the final database balance.
            Account updatedAccount = accountRepository.findById(accountId).orElseThrow();

            BigDecimal finalBalance = updatedAccount.getBalance();

            assertTrue(
                    finalBalance.compareTo(new BigDecimal("0")) >= 0,
                    "Account balance must never be negative");

            // Only ₹3,000 or ₹5,000 should remain.
            assertTrue(
                    finalBalance.compareTo(new BigDecimal("3000")) == 0 ||
                            finalBalance.compareTo(new BigDecimal("5000")) == 0);

            System.out.println("First withdrawal succeeded: "
                    + firstSucceeded);

            System.out.println("Second withdrawal succeeded: "
                    + secondSucceeded);

            System.out.println("Final balance: ₹" + finalBalance);

        } finally {
            executor.shutdownNow();
        }
    }


    @Test
    void duplicateTransactionShouldNotCreditTwice()
            throws Exception {

        Account account = accountService.createAccount(
            1L,
            "SAVINGS",
            BigDecimal.ZERO
        );

        Long accountId = account.getAccountId();

        String transactionId =
            "DUP-" + UUID.randomUUID();

        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        CountDownLatch start =
            new CountDownLatch(1);

        try {

            Callable<Boolean> task = () -> {

                start.await();

                try {
                    accountService.deposit(
                        accountId,
                        new BigDecimal("1000"),
                        transactionId
                    );

                    return true;

                } catch (ResponseStatusException ex) {
                    return false;
                }
            };

            Future<Boolean> first = executor.submit(task);
            Future<Boolean> second = executor.submit(task);

            start.countDown();

            int successes = 0;

            if (first.get()) successes++;
            if (second.get()) successes++;

            assertEquals(1, successes);

            Account updated =
                accountRepository.findById(accountId).orElseThrow();

            assertEquals(
                0,
                updated.getBalance().compareTo(
                    new BigDecimal("1000")
                )
            );

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void failedTransferMustNotChangeBalances() {

        Account source = accountService.createAccount(
            1L,
            "SAVINGS",
            new BigDecimal("10000")
        );

        Account destination = accountService.createAccount(
            1L,
            "SAVINGS",
            new BigDecimal("2000")
        );

        assertThrows(
            ResponseStatusException.class,
            () -> accountService.transfer(
                source.getAccountId(),
                destination.getAccountId(),
                new BigDecimal("15000"),
                "ROLLBACK-" + UUID.randomUUID()
            )
        );

        Account updatedSource =
            accountRepository.findById(
                source.getAccountId()
            ).orElseThrow();

        Account updatedDestination =
            accountRepository.findById(
                destination.getAccountId()
            ).orElseThrow();

        assertEquals(
            0,
            updatedSource.getBalance().compareTo(
                new BigDecimal("10000")
            )
        );

        assertEquals(
            0,
            updatedDestination.getBalance().compareTo(
                new BigDecimal("2000")
            )
        );
    }

    private boolean attemptWithdrawal(
            Long accountId,
            BigDecimal amount,
            String transactionId) {

        try {

            accountService.withdraw(
                    accountId,
                    amount,
                    transactionId);

            return true;

        } catch (ResponseStatusException ex) {

            assertEquals(
                    HttpStatus.BAD_REQUEST,
                    ex.getStatusCode());

            assertEquals(
                    "Insufficient balance",
                    ex.getReason());

            return false;
        }
    }
}
