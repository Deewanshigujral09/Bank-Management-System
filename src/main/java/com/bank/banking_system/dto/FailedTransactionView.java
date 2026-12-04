package com.bank.banking_system.dto;

import java.time.LocalDateTime;

public record FailedTransactionView(
        Long failureId,
        String transactionId,
        String customerName,
        String accountNumber,
        String failureCategory,
        String failureReason,
        LocalDateTime createdAt) {
}
