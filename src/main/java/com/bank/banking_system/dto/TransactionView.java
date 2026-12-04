package com.bank.banking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionView(
        String transactionId,
        String transactionType,
        String sourceCustomerName,
        String sourceAccountNumber,
        String destinationCustomerName,
        String destinationAccountNumber,
        BigDecimal amount,
        String status,
        String failureReason,
        String channel,
        LocalDateTime createdAt,
        LocalDateTime processedAt) {
}
