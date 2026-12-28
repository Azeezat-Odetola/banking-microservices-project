package com.azeezat.account.service.repository;

import com.azeezat.account.service.entity.AccountOperation;
import com.azeezat.account.service.entity.AccountOperationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountOperationRepository
        extends JpaRepository<AccountOperation, Long> {

    Optional<AccountOperation> findByTransactionReferenceAndAccountIdAndOperationType(
            String transactionReference,
            Long accountId,
            AccountOperationType operationType
    );
    boolean existsByTransactionReferenceAndAccountIdAndOperationType(
            String transactionReference,
            Long accountId,
            AccountOperationType operationType
    );
}