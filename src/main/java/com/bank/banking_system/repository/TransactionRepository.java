
package com.bank.banking_system.repository;

import com.bank.banking_system.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface TransactionRepository
        extends JpaRepository<BankTransaction, String> {

    // Account-wise transaction history
    List<BankTransaction> findBySourceAccountIdOrDestinationAccountIdOrderByCreatedAtDesc(
            Long sourceAccountId,
            Long destinationAccountId
    );

    // Filter by transaction type
    List<BankTransaction> findByTransactionTypeOrderByCreatedAtDesc(
            String transactionType
    );

    // Filter by transaction status
    List<BankTransaction> findByStatusOrderByCreatedAtDesc(
            String status
    );

    // Filter by type and status
    List<BankTransaction> findByTransactionTypeAndStatusOrderByCreatedAtDesc(
            String transactionType,
            String status
    );

    // Filter transactions between two dates
    List<BankTransaction> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}
