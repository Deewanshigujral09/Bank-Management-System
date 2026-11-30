
package com.bank.banking_system.service;

import com.bank.banking_system.entity.TransactionAudit;
import com.bank.banking_system.repository.TransactionAuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionAuditService {

    private final TransactionAuditRepository auditRepository;

    public TransactionAuditService(
            TransactionAuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public TransactionAudit saveAudit(
            String transactionId,
            Long accountId,
            String action,
            String result,
            String reason) {

        TransactionAudit audit = new TransactionAudit();

        audit.setTransactionId(transactionId);
        audit.setAccountId(accountId);
        audit.setAction(action);
        audit.setResult(result);
        audit.setReason(reason);
        audit.setThreadName(Thread.currentThread().getName());

        return auditRepository.save(audit);
    }

    public List<TransactionAudit> getAllAudits() {
        return auditRepository.findAll();
    }

    public List<TransactionAudit> getAccountAudits(Long accountId) {
        return auditRepository
                .findByAccountIdOrderByCreatedAtDesc(accountId);
    }
}
