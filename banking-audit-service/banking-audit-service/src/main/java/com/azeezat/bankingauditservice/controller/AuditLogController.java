
package com.azeezat.bankingauditservice.controller;

import com.azeezat.bankingauditservice.entity.AuditLog;
import com.azeezat.bankingauditservice.service.AuditLogService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public Page<AuditLog> getAllAuditLogs(
            @PageableDefault(size = 10, sort = "timestamp")
            Pageable pageable
    ) {
        return auditLogService.getAllAuditLogs(pageable);
    }

    @GetMapping("/{id}")
    public AuditLog getAuditLogById(@PathVariable Long id) {
        return auditLogService.getAuditLogById(id);
    }

    @GetMapping("/reference/{reference}")
    public AuditLog getByTransactionReference(
            @PathVariable String reference
    ) {
        return auditLogService.getByTransactionReference(reference);
    }

    @GetMapping("/account/{accountId}")
    public Page<AuditLog> getByAccountId(
            @PathVariable Long accountId,
            @PageableDefault(size = 10, sort = "timestamp")
            Pageable pageable
    ) {
        return auditLogService.getByAccountId(accountId, pageable);
    }
}
