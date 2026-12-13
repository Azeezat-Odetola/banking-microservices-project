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
import com.azeezat.transaction.service.client.AccountServiceClient;
import com.azeezat.transaction.service.util.TransactionReferenceGenerator;

import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final AccountServiceClient accountServiceClient;

    public TransactionServiceImpl(TransactionRepository transactionRepository, LedgerEntryRepository ledgerEntryRepository, AccountServiceClient accountServiceClient) {
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.accountServiceClient = accountServiceClient;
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

        // 5. Ask Account Service to credit the account
        accountServiceClient.creditAccount(
                request.getAccountId(),
                request.getAmount(),
                request.getCurrency(),
                reference
        );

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

        // 5. Request account debit
        accountServiceClient.debitAccount(
                request.getAccountId(),
                request.getAmount(),
                request.getCurrency(),
                reference
        );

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

        // 5. Debit source account
        accountServiceClient.debitAccount(
                request.getSourceAccountId(),
                request.getAmount(),
                request.getCurrency(),
                reference
        );

        // 6. Credit destination account
        accountServiceClient.creditAccount(
                request.getDestinationAccountId(),
                request.getAmount(),
                request.getCurrency(),
                reference
        );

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
    public List<TransactionResponse> getAccountTransactions(Long accountId) {

        return transactionRepository
                .findBySourceAccountIdOrDestinationAccountId(accountId, accountId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}