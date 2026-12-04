package com.bank.banking_system.dto;

public record AccountIdentity(
        Long accountId,
        String accountNumber,
        String customerName) {
}
