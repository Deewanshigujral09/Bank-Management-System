
package com.bank.banking_system.controller;

import com.bank.banking_system.entity.FailedTransaction;
import com.bank.banking_system.service.FailedTransactionService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/failed-transactions")
@CrossOrigin(origins = "http://localhost:5173")
public class FailedTransactionController {

    private final FailedTransactionService service;

    public FailedTransactionController(
            FailedTransactionService service) {
        this.service = service;
    }

    @GetMapping
    public List<FailedTransaction> getAll(
            Authentication authentication) {

        boolean admin = authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                    a.getAuthority().equals("ROLE_ADMIN"));

        if (!admin) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Admin access required"
            );
        }

        return service.getAllFailures();
    }
}
