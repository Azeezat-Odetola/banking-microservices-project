package com.azeezat.transaction.service.repository;

import com.azeezat.transaction.service.entity.Transaction;
import com.azeezat.transaction.service.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionReference(String transactionReference);

    boolean existsByTransactionReference(String transactionReference);
    List<Transaction> findBySourceAccountIdOrDestinationAccountId(
            Long sourceAccountId,
            Long destinationAccountId
    );

    List<Transaction> findByTransactionStatus(TransactionStatus transactionStatus);
}