
package com.bank.banking_system.service;

import com.bank.banking_system.entity.Account;
import com.bank.banking_system.entity.User;
import com.bank.banking_system.repository.AccountRepository;
import com.bank.banking_system.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountAccessService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountAccessService(
            AccountRepository accountRepository,
            UserRepository userRepository) {

        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    // Find the customer ID linked to the logged-in username
    @Transactional(readOnly = true)
    public Long getCustomerId(String username) {

        User user = userRepository.findWithCustomerByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        if (user.getCustomer() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This user is not linked to a customer account");
        }

        return user.getCustomer().getId();
    }

    // Verify that an account belongs to the logged-in customer
    @Transactional(readOnly = true)
    public void verifyOwnership(Long accountId, String username) {

        Long customerId = getCustomerId(username);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Account not found"));

        if (!account.getCustomerId().equals(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this account");
        }
    }
}
