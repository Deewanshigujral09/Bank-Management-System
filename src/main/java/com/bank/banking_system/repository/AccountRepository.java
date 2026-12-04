
package com.bank.banking_system.repository;

import com.bank.banking_system.dto.AccountIdentity;
import com.bank.banking_system.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.Optional;
import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountId = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    Optional<Account> findByAccountNumber(String accountNumber);

    @Query("""
        SELECT new com.bank.banking_system.dto.AccountIdentity(
            a.accountId, a.accountNumber, c.fullName)
        FROM Account a
        JOIN a.customer c
        WHERE a.accountId IN :accountIds
        """)
    List<AccountIdentity> findAccountIdentitiesByAccountIdIn(
            @Param("accountIds") Collection<Long> accountIds);

    // Check duplicate account number
    boolean existsByAccountNumber(String accountNumber);

    // Get all accounts of a customer
    List<Account> findByCustomer_Id(Long customerId);
}
