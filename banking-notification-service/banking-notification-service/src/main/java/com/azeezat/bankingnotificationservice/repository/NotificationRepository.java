
package com.azeezat.bankingnotificationservice.repository;

import com.azeezat.bankingnotificationservice.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification> findAllByAccountIdOrderByCreatedAtDesc(
            Long accountId,
            Pageable pageable
    );

    Optional<Notification> findByIdAndAccountId(
            Long id,
            Long accountId
    );

    boolean existsByTransactionReferenceAndAccountId(
            String transactionReference,
            Long accountId
    );

    long countByAccountIdAndReadFalse(Long accountId);
}
