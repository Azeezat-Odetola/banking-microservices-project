package com.azeezat.transaction.service.service.impl;

import com.azeezat.transaction.service.client.AccountServiceClient;
import com.azeezat.transaction.service.service.TransactionService;
import com.azeezat.transaction.service.dto.*;
import com.azeezat.transaction.service.repository.TransactionRepository;
import com.azeezat.transaction.service.repository.LedgerEntryRepository;
import org.springframework.stereotype.Service;

import com.azeezat.transaction.service.exception.TransactionNotFoundException;
import com.azeezat.transaction.service.entity.Transaction;
import com.azeezat.transaction.service.entity.TransactionType;
import com.azeezat.transaction.service.entity.TransactionStatus;
import com.azeezat.transaction.service.entity.LedgerEntry;
import com.azeezat.transaction.service.entity.LedgerEntryType;
import com.azeezat.transaction.service.util.TransactionReferenceGenerator;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;


import com.azeezat.transaction.service.event.TransactionEvent;
import com.azeezat.transaction.service.event.TransactionEventProducer;




@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final AccountServiceClient accountServiceClient;
    private final TransactionEventProducer transactionEventProducer;

    public TransactionServiceImpl(TransactionRepository transactionRepository, LedgerEntryRepository ledgerEntryRepository, AccountServiceClient accountServiceClient, TransactionEventProducer transactionEventProducer) {
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.accountServiceClient = accountServiceClient;
        this.transactionEventProducer = transactionEventProducer;
    }

    private void publishTransactionCompletedEvent(Transaction transaction) {

        TransactionEvent event = new TransactionEvent(
                "TRANSACTION_COMPLETED",
                transaction.getTransactionReference(),
                transaction.getSourceAccountId(),
                transaction.getDestinationAccountId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                String.valueOf(transaction.getTransactionType()),
                transaction.getDescription(),
                transaction.getCreatedAt().toString()
        );


        transactionEventProducer.publishTransactionCompletedEvent(event);
    }


    @Override
    public TransactionResponse deposit(DepositRequest request) {

        // 1. Create a unique transaction reference
        String reference = TransactionReferenceGenerator.generate();

        // 2. Create the transaction record
        Transaction transaction = new Transaction();

        transaction.setTransactionReference(reference);
        transaction.setDestinationAccountId(request.getAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setTransactionStatus(TransactionStatus.PENDING);
        transaction.setDescription(request.getDescription());

        // 3. Save the transaction
        transactionRepository.save(transaction);

        // 4. Mark it as processing
        transaction.setTransactionStatus(TransactionStatus.PROCESSING);
        transactionRepository.save(transaction);

        // 5
        AccountOperationRequest operationRequest = new AccountOperationRequest();

        operationRequest.setAmount(request.getAmount());
        operationRequest.setCurrency(request.getCurrency());
        operationRequest.setTransactionReference(reference);

        try {
            accountServiceClient.creditAccount(
                    request.getAccountId(),
                    operationRequest
            );
        } catch (RuntimeException ex) {
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw ex;
        }

        // 6. Create a ledger entry
        LedgerEntry ledgerEntry = new LedgerEntry();

        ledgerEntry.setTransactionId(transaction.getId());
        ledgerEntry.setAccountId(request.getAccountId());
        ledgerEntry.setEntryType(LedgerEntryType.CREDIT);
        ledgerEntry.setAmount(request.getAmount());
        ledgerEntry.setCurrency(request.getCurrency());

        ledgerEntryRepository.save(ledgerEntry);

        // 7. Mark the transaction as successful
        transaction.setTransactionStatus(TransactionStatus.SUCCESSFUL);
        transactionRepository.save(transaction);
        publishTransactionCompletedEvent(transaction);
        // 8. Return the transaction response
        return mapToResponse(transaction);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {

        TransactionResponse response = new TransactionResponse();

        response.setId(transaction.getId());
        response.setTransactionReference(transaction.getTransactionReference());
        response.setSourceAccountId(transaction.getSourceAccountId());
        response.setDestinationAccountId(transaction.getDestinationAccountId());
        response.setAmount(transaction.getAmount());
        response.setCurrency(transaction.getCurrency());
        response.setTransactionType(transaction.getTransactionType());
        response.setTransactionStatus(transaction.getTransactionStatus());
        response.setDescription(transaction.getDescription());
        response.setCreatedAt(transaction.getCreatedAt());

        return response;
    }


    @Override
    public TransactionResponse withdraw(WithdrawalRequest request) {

        // 1. Generate transaction reference
        String reference = TransactionReferenceGenerator.generate();

        // 2. Create transaction
        Transaction transaction = new Transaction();

        transaction.setTransactionReference(reference);
        transaction.setSourceAccountId(request.getAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setTransactionStatus(TransactionStatus.PENDING);
        transaction.setDescription(request.getDescription());

        // 3. Save transaction
        transactionRepository.save(transaction);

        // 4. Mark as processing
        transaction.setTransactionStatus(TransactionStatus.PROCESSING);
        transactionRepository.save(transaction);

        // 5.

        AccountOperationRequest operationRequest = new AccountOperationRequest();

        operationRequest.setAmount(request.getAmount());
        operationRequest.setCurrency(request.getCurrency());
        operationRequest.setTransactionReference(reference);

        try {
            accountServiceClient.debitAccount(
                    request.getAccountId(),
                    operationRequest
            );
        } catch (RuntimeException ex) {
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw ex;
        }

        // 6. Create debit ledger entry
        LedgerEntry ledgerEntry = new LedgerEntry();

        ledgerEntry.setTransactionId(transaction.getId());
        ledgerEntry.setAccountId(request.getAccountId());
        ledgerEntry.setEntryType(LedgerEntryType.DEBIT);
        ledgerEntry.setAmount(request.getAmount());
        ledgerEntry.setCurrency(request.getCurrency());

        ledgerEntryRepository.save(ledgerEntry);

        // 7. Mark transaction as successful
        transaction.setTransactionStatus(TransactionStatus.SUCCESSFUL);
        transactionRepository.save(transaction);
        publishTransactionCompletedEvent(transaction);
        // 8. Return response
        return mapToResponse(transaction);
    }


    @Override
    public TransactionResponse transfer(TransferRequest request) {
        if (request.getSourceAccountId().equals(request.getDestinationAccountId())) {
            throw new IllegalArgumentException(
                    "Source and destination accounts must be different"
            );
        }
        // 1. Generate transaction reference
        String reference = TransactionReferenceGenerator.generate();

        // 2. Create transaction
        Transaction transaction = new Transaction();

        transaction.setTransactionReference(reference);
        transaction.setSourceAccountId(request.getSourceAccountId());
        transaction.setDestinationAccountId(request.getDestinationAccountId());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setTransactionType(TransactionType.TRANSFER);
        transaction.setTransactionStatus(TransactionStatus.PENDING);
        transaction.setDescription(request.getDescription());

        // 3. Save transaction
        transactionRepository.save(transaction);

        // 4. Mark as processing
        transaction.setTransactionStatus(TransactionStatus.PROCESSING);
        transactionRepository.save(transaction);

        AccountOperationRequest operationRequest = new AccountOperationRequest();

        operationRequest.setAmount(request.getAmount());
        operationRequest.setCurrency(request.getCurrency());
        operationRequest.setTransactionReference(reference);

// Step 1: Debit source account
        try {
            accountServiceClient.debitAccount(
                    request.getSourceAccountId(),
                    operationRequest
            );
        } catch (RuntimeException ex) {
            transaction.setTransactionStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);
            throw ex;
        }

// Step 2: Credit destination account
        try {
            accountServiceClient.creditAccount(
                    request.getDestinationAccountId(),
                    operationRequest
            );
        } catch (RuntimeException creditException) {

            // Destination credit failed. Restore source account.
            try {
                accountServiceClient.reverseDebitAccount(
                        request.getSourceAccountId(),
                        operationRequest
                );

                transaction.setTransactionStatus(TransactionStatus.REVERSED);
                transactionRepository.save(transaction);

            } catch (RuntimeException reversalException) {

                // Compensation failed. Keep transaction visible for recovery.
                transactionRepository.save(transaction);

                throw new IllegalStateException(
                        "Transfer failed and debit reversal also failed. "
                                + "Manual reconciliation is required.",
                        reversalException
                );
            }

            throw creditException;
        }


        // 7. Create debit ledger entry
        LedgerEntry debitEntry = new LedgerEntry();

        debitEntry.setTransactionId(transaction.getId());
        debitEntry.setAccountId(request.getSourceAccountId());
        debitEntry.setEntryType(LedgerEntryType.DEBIT);
        debitEntry.setAmount(request.getAmount());
        debitEntry.setCurrency(request.getCurrency());

        ledgerEntryRepository.save(debitEntry);

        // 8. Create credit ledger entry
        LedgerEntry creditEntry = new LedgerEntry();

        creditEntry.setTransactionId(transaction.getId());
        creditEntry.setAccountId(request.getDestinationAccountId());
        creditEntry.setEntryType(LedgerEntryType.CREDIT);
        creditEntry.setAmount(request.getAmount());
        creditEntry.setCurrency(request.getCurrency());

        ledgerEntryRepository.save(creditEntry);

        // 9. Mark transaction as successful
        transaction.setTransactionStatus(TransactionStatus.SUCCESSFUL);
        transactionRepository.save(transaction);
        publishTransactionCompletedEvent(transaction);


        // 10. Return response
        return mapToResponse(transaction);
    }


    @Override
    public TransactionResponse getTransactionByReference(String reference) {

        Transaction transaction = transactionRepository
                .findByTransactionReference(reference)
                .orElseThrow(() -> new TransactionNotFoundException(
                        "Transaction not found: " + reference

                ));

        return mapToResponse(transaction);
    }


    @Override
    public Page<TransactionResponse> getAccountTransactions(
            Long accountId,
            TransactionType transactionType,
            TransactionStatus transactionStatus,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending()
        );

        return transactionRepository.findAccountTransactions(
                accountId,
                transactionType,
                transactionStatus,
                pageable
        ).map(this::mapToResponse);
    }
}