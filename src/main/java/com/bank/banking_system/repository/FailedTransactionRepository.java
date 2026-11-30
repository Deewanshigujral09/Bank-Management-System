
package com.bank.banking_system.repository;

import com.bank.banking_system.entity.FailedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FailedTransactionRepository
        extends JpaRepository<FailedTransaction, Long> {

    List<FailedTransaction> findByFailureCategory(String failureCategory);

    List<FailedTransaction> findAllByOrderByCreatedAtDesc();
}
