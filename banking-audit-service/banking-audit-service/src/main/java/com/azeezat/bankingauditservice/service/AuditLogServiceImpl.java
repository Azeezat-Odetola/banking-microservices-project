
package com.azeezat.bankingauditservice.service;

import com.azeezat.bankingauditservice.entity.AuditLog;
import com.azeezat.bankingauditservice.event.TransactionEvent;
import com.azeezat.bankingauditservice.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    @Transactional
    public void recordTransactionEvent(TransactionEvent event) {

        if (auditLogRepository.existsByTransactionReference(
                event.transactionReference())) {
            return;
        }

        AuditLog auditLog = AuditLog.builder()
                .action(event.eventType())
                .serviceName("banking-transaction-service")
                .entityType("TRANSACTION")
                .entityId(event.transactionReference())
                .description(event.description())
                .transactionReference(event.transactionReference())
                .amount(event.amount())
                .currency(event.currency())
                .sourceAccountId(event.sourceAccountId())
                .destinationAccountId(event.destinationAccountId())
                .occurredAt(LocalDateTime.parse(event.occurredAt()))
                .build();

        auditLogRepository.save(auditLog);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getAllAuditLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLog getAuditLogById(Long id) {
        return auditLogRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Audit log not found with ID: " + id
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLog getByTransactionReference(String reference) {
        return auditLogRepository.findByTransactionReference(reference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Audit log not found for reference: " + reference
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AuditLog> getByAccountId(
            Long accountId,
            Pageable pageable
    ) {
        return auditLogRepository
                .findBySourceAccountIdOrDestinationAccountId(
                        accountId,
                        accountId,
                        pageable
                );
    }
}
