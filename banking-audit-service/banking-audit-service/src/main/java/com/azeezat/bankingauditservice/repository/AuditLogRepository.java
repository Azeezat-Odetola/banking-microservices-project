
package com.azeezat.bankingauditservice.repository;

import com.azeezat.bankingauditservice.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Optional<AuditLog> findByTransactionReference(String transactionReference);

    boolean existsByTransactionReference(String transactionReference);

    Page<AuditLog> findBySourceAccountIdOrDestinationAccountId(
            Long sourceAccountId,
            Long destinationAccountId,
            Pageable pageable
    );
}
