
package com.azeezat.transaction.service.repository;

import com.azeezat.transaction.service.entity.Transaction;
import com.azeezat.transaction.service.entity.TransactionStatus;
import com.azeezat.transaction.service.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionReference(String transactionReference);

    boolean existsByTransactionReference(String transactionReference);

    @Query("""
            SELECT t FROM Transaction t
            WHERE (t.sourceAccountId = :accountId
                   OR t.destinationAccountId = :accountId)
            AND (:transactionType IS NULL
                 OR t.transactionType = :transactionType)
            AND (:transactionStatus IS NULL
                 OR t.transactionStatus = :transactionStatus)
            """)
    Page<Transaction> findAccountTransactions(
            @Param("accountId") Long accountId,
            @Param("transactionType") TransactionType transactionType,
            @Param("transactionStatus") TransactionStatus transactionStatus,
            Pageable pageable
    );
}
