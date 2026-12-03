package com.bank.banking_system.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<?> insufficient(
            InsufficientBalanceException ex) {

        return ResponseEntity.badRequest().body(
            Map.of("status", "FAILED", "reason", ex.getMessage())
        );
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<?> accountNotFound(
            AccountNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            Map.of("status", "REJECTED", "reason", ex.getMessage())
        );
    }

    @ExceptionHandler(DuplicateTransactionException.class)
    public ResponseEntity<?> duplicate(
            DuplicateTransactionException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            Map.of("status", "REJECTED", "reason", ex.getMessage())
        );
    }

    @ExceptionHandler(InvalidTransactionException.class)
    public ResponseEntity<?> invalid(
            InvalidTransactionException ex) {

        return ResponseEntity.badRequest().body(
            Map.of("status", "REJECTED", "reason", ex.getMessage())
        );
    }
}