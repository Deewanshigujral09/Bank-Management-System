
package com.bank.banking_system.service;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.entity.BankTransaction;
import com.bank.banking_system.entity.Customer;

import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.CustomerRepository;
import com.bank.banking_system.repository.TransactionRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.bank.banking_system.exception.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AccountService {

    private static final Logger logger =
        LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionAuditService auditService;
    private final FailedTransactionService failedTransactionService;
    private final TransactionTemplate transactionTemplate;

    public AccountService(
            AccountRepository accountRepository,
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository,
            TransactionAuditService auditService,
            FailedTransactionService failedTransactionService,
            TransactionTemplate transactionTemplate) {

        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
        this.auditService = auditService;
        this.failedTransactionService = failedTransactionService;
        this.transactionTemplate = transactionTemplate;
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public List<Account> getAccountsByCustomer(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found"
            );
        }

        return accountRepository.findByCustomer_Id(customerId);
    }

    // Create a new bank account
    public Account createAccount(
            Long customerId,
            String accountType,
            BigDecimal initialBalance) {

        if (customerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer ID is required");
        }

        if (accountType == null || accountType.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account type is required");
        }

        if (initialBalance == null) {
            initialBalance = BigDecimal.ZERO;
        }

        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Initial balance cannot be negative");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"));

        String accountNumber;

        do {
            accountNumber = "BANK" +
                    UUID.randomUUID()
                            .toString()
                            .replace("-", "")
                            .substring(0, 8)
                            .toUpperCase();

        } while (accountRepository.existsByAccountNumber(accountNumber));

        Account account = new Account();

        account.setAccountNumber(accountNumber);
        account.setCustomer(customer);
        account.setAccountType(accountType.toUpperCase());
        account.setBalance(initialBalance);
        account.setStatus("ACTIVE");

        return accountRepository.save(account);
    }

    public Account getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"));
    }

    public Long getAccountIdByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Recipient account number is required");
        }

        String normalizedAccountNumber =
                accountNumber.trim().toUpperCase(Locale.ROOT);

        return accountRepository.findByAccountNumber(normalizedAccountNumber)
                .map(Account::getAccountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recipient account not found"));
    }

    public Account updateAccountStatus(
        Long accountId,
        String status) {

        if (status == null ||
                (!status.equals("ACTIVE") &&
                !status.equals("INACTIVE"))) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid account status"
                );
        }

        Account account = accountRepository
                .findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        account.setStatus(status);

        return accountRepository.save(account);
        }

    // Validate transaction ID and check for duplicates
    private void validateTransactionId(String transactionId) {

        if (transactionId == null || transactionId.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction ID is required");
        }

        if (transactionId.length() > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transaction ID cannot exceed 50 characters");
        }

        if (transactionRepository.existsById(transactionId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Duplicate transaction ID: " + transactionId);
        }
    }

    // Save transaction using the ID supplied by the client
    private void saveTransaction(
            String transactionId,
            Long sourceId,
            Long destinationId,
            BigDecimal amount,
            String type) {

        BankTransaction transaction = new BankTransaction();

        transaction.setTransactionId(transactionId);
        transaction.setSourceAccountId(sourceId);
        transaction.setDestinationAccountId(destinationId);
        transaction.setAmount(amount);
        transaction.setTransactionType(type);
        transaction.setStatus("SUCCESS");
        transaction.setChannel("INTERNET_BANKING");
        transaction.setProcessedAt(LocalDateTime.now());

        // Flush immediately so the database checks the unique primary key
        transactionRepository.saveAndFlush(transaction);

        Long auditAccountId =
                sourceId != null ? sourceId : destinationId;

        auditService.saveAudit(
                transactionId,
                auditAccountId,
                type,
                "SUCCESS",
                null
        );
    }

    

    // Deposit
    public Account deposit(
            Long id,
            BigDecimal amount,
            String transactionId) {

        long startTime = System.currentTimeMillis();

        logger.info(
                "Transaction started | transactionId={} | accountId={} | operation=DEPOSIT | thread={}",
                transactionId, id, Thread.currentThread().getName()
        );
        MDC.put("transactionId", transactionId);
        MDC.put("accountId", String.valueOf(id));
        MDC.put("operation", "DEPOSIT");
        MDC.put("thread", Thread.currentThread().getName());
        try {
            validateAmount(amount, "Deposit");

            Account result = transactionTemplate.execute(status -> {

                Account account = accountRepository.findByIdForUpdate(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Account not found"));

                validateTransactionId(transactionId);

                if (!"ACTIVE".equals(account.getStatus())) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Account is not active");
                }

                account.setBalance(account.getBalance().add(amount));
                accountRepository.save(account);

                saveTransaction(
                        transactionId, null, id, amount, "DEPOSIT"
                );

                return account;
            });

            logger.info(
                    "Transaction successful | transactionId={} | accountId={} | operation=DEPOSIT | duration={} ms",
                    transactionId, id,
                    System.currentTimeMillis() - startTime
            );

            return result;

        } catch (DataIntegrityViolationException ex) {

            logger.warn(
                    "Transaction failed | transactionId={} | accountId={} | reason=Duplicate ID",
                    transactionId, id
            );

            throw duplicateTransactionException();

        } catch (RuntimeException ex) {

            logger.error(
                    "Transaction failed | transactionId={} | accountId={} | reason={} | duration={} ms",
                    transactionId, id, ex.getMessage(),
                    System.currentTimeMillis() - startTime
            );

            throw ex;
        }
        finally {
                MDC.clear();
        }
    }



    // Withdrawal
    public Account withdraw(
            Long id,
            BigDecimal amount,
            String transactionId) {

        long startTime = System.currentTimeMillis();

        logger.info(
                "Transaction started | transactionId={} | accountId={} | operation=WITHDRAWAL | thread={}",
                transactionId, id, Thread.currentThread().getName()
        );
        MDC.put("transactionId", transactionId);
        MDC.put("accountId", String.valueOf(id));
        MDC.put("operation", "WITHDRAWAL");
        MDC.put("thread", Thread.currentThread().getName());
        try {
            validateAmount(amount, "Withdrawal");

            Account result = transactionTemplate.execute(status -> {

                Account account = accountRepository.findByIdForUpdate(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Account not found"));

                validateTransactionId(transactionId);

                if (!"ACTIVE".equals(account.getStatus())) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST, "Account is not active");
                }

                if (account.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                            "Insufficient balance");
                }

                account.setBalance(account.getBalance().subtract(amount));
                accountRepository.save(account);

                saveTransaction(
                        transactionId, id, null, amount, "WITHDRAWAL"
                );

                return account;
            });

            logger.info(
                    "Transaction successful | transactionId={} | accountId={} | operation=WITHDRAWAL | duration={} ms",
                    transactionId, id,
                    System.currentTimeMillis() - startTime
            );

            return result;

        } catch (InsufficientBalanceException ex) {

            logger.warn(
                    "Transaction failed | transactionId={} | accountId={} | reason=Insufficient balance",
                    transactionId, id
            );

           failedTransactionService.recordFailure(
                transactionId,
                id,
                amount,
                "WITHDRAWAL",
                "Insufficient balance"
           );

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Insufficient balance");

        } catch (DataIntegrityViolationException ex) {

            logger.warn(
                    "Transaction failed | transactionId={} | accountId={} | reason=Duplicate ID",
                    transactionId, id
            );

            throw duplicateTransactionException();

        } catch (RuntimeException ex) {

            logger.error(
                    "Transaction failed | transactionId={} | accountId={} | reason={} | duration={} ms",
                    transactionId, id, ex.getMessage(),
                    System.currentTimeMillis() - startTime
            );

            throw ex;
        }
        finally {
                MDC.clear();
        }
    }


    // Transfer

    // Transfer
    public void transfer(
            Long senderId,
            Long receiverId,
            BigDecimal amount,
            String transactionId) {

        long startTime = System.currentTimeMillis();

        logger.info(
                "Transaction started | transactionId={} | senderId={} | receiverId={} | operation=TRANSFER | thread={}",
                transactionId, senderId, receiverId,
                Thread.currentThread().getName()
        );
        MDC.put("transactionId", transactionId);
        MDC.put("accountId", String.valueOf(senderId));
        MDC.put("operation", "TRANSFER");
        MDC.put("thread", Thread.currentThread().getName());
        try {
            if (senderId == null || receiverId == null ||
                    senderId.equals(receiverId)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid sender or receiver account");
            }

            validateAmount(amount, "Transfer");

            transactionTemplate.execute(status -> {

                // Lock accounts in ascending order to reduce deadlocks
                Long firstId = Math.min(senderId, receiverId);
                Long secondId = Math.max(senderId, receiverId);

                Account firstAccount = accountRepository
                        .findByIdForUpdate(firstId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Account not found"));

                Account secondAccount = accountRepository
                        .findByIdForUpdate(secondId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Account not found"));

                validateTransactionId(transactionId);

                Account sender = senderId.equals(firstId)
                        ? firstAccount : secondAccount;

                Account receiver = receiverId.equals(firstId)
                        ? firstAccount : secondAccount;

                if (!"ACTIVE".equals(sender.getStatus()) ||
                        !"ACTIVE".equals(receiver.getStatus())) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Both accounts must be active");
                }

                if (sender.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException(
                            "Insufficient balance");
                }

                sender.setBalance(sender.getBalance().subtract(amount));
                receiver.setBalance(receiver.getBalance().add(amount));

                accountRepository.save(sender);
                accountRepository.save(receiver);

                saveTransaction(
                        transactionId, senderId, receiverId,
                        amount, "TRANSFER"
                );

                return null;
            });

            logger.info(
                    "Transaction successful | transactionId={} | senderId={} | receiverId={} | operation=TRANSFER | duration={} ms",
                    transactionId, senderId, receiverId,
                    System.currentTimeMillis() - startTime
            );

        } catch (InsufficientBalanceException ex) {

            logger.warn(
                    "Transaction failed | transactionId={} | senderId={} | reason=Insufficient balance",
                    transactionId, senderId
            );

            failedTransactionService.recordFailure(
                transactionId,
                senderId,
                amount,
                "TRANSFER",
                "Insufficient balance"
        );

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Insufficient balance");

        } catch (DataIntegrityViolationException ex) {

            logger.warn(
                    "Transaction failed | transactionId={} | senderId={} | reason=Duplicate ID",
                    transactionId, senderId
            );

            throw duplicateTransactionException();

        } catch (RuntimeException ex) {

            logger.error(
                    "Transaction failed | transactionId={} | senderId={} | reason={} | duration={} ms",
                    transactionId, senderId, ex.getMessage(),
                    System.currentTimeMillis() - startTime
            );

            throw ex;
        }
        finally {
                MDC.clear();
        }
    }


    private void validateAmount(BigDecimal amount, String operation) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    operation + " amount must be greater than zero");
        }
    }

    private ResponseStatusException duplicateTransactionException() {

        return new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Duplicate transaction ID. This transaction has already been processed.");
    }

//     private static class InsufficientBalanceException
//             extends RuntimeException {

//         public InsufficientBalanceException(String message) {
//             super(message);
//         }
//     }
}
