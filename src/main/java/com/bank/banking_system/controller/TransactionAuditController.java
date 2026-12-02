
package com.bank.banking_system.controller;

import com.bank.banking_system.entity.TransactionAudit;
import com.bank.banking_system.service.TransactionAuditService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin(origins = "http://localhost:5173")
public class TransactionAuditController {

    private final TransactionAuditService service;

    public TransactionAuditController(
            TransactionAuditService service) {
        this.service = service;
    }

    @GetMapping
    public List<TransactionAudit> getAll(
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

        return service.getAllAudits();
    }
}