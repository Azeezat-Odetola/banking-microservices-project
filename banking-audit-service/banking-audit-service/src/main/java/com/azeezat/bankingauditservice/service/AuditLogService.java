
package com.azeezat.bankingauditservice.service;

import com.azeezat.bankingauditservice.entity.AuditLog;
import com.azeezat.bankingauditservice.event.TransactionEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuditLogService {

    void recordTransactionEvent(TransactionEvent event);

    Page<AuditLog> getAllAuditLogs(Pageable pageable);

    AuditLog getAuditLogById(Long id);

    AuditLog getByTransactionReference(String reference);

    Page<AuditLog> getByAccountId(Long accountId, Pageable pageable);
}
