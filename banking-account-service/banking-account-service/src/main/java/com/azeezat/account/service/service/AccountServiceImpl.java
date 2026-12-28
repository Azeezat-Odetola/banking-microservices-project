package com.azeezat.account.service.service;

import com.azeezat.account.service.dto.CreateRequest;
import com.azeezat.account.service.entity.Account;
import com.azeezat.account.service.entity.Status;
import com.azeezat.account.service.exception.InvalidAccountOperationException;
import com.azeezat.account.service.exception.ResourceNotFoundException;
import com.azeezat.account.service.repository.AccountRepository;
import org.springframework.stereotype.Service;
import com.azeezat.account.service.repository.AccountOperationRepository;


import com.azeezat.account.service.entity.AccountOperation;
import com.azeezat.account.service.entity.AccountOperationType;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {
private final AccountRepository accountRepository;
    private final AccountOperationRepository accountOperationRepository;

private final SecureRandom random = new SecureRandom();

    public AccountServiceImpl(AccountRepository accountRepository, AccountOperationRepository accountOperationRepository) {
        this.accountRepository = accountRepository;
        this.accountOperationRepository = accountOperationRepository;
    }

    public String generateAccountNumber(){
        return String.valueOf(1000000000 + random.nextLong(9000000000L));
    }


    @Override
    public Account createAccount(CreateRequest request) {

        String accountNumber;

        do {
            accountNumber = generateAccountNumber();
        } while (accountRepository.existsByAccountNumber(accountNumber));

        Account account = new Account();

        account.setAccountNumber(accountNumber);
        account.setAccountName(request.getAccountName());
        account.setCurrency(request.getCurrency());
        account.setStatus(Status.ACTIVE);
        account.setCustomerId(request.getCustomerId());
        account.setAccountType(request.getAccountType());
        account.setAccountBalance(BigDecimal.ZERO);

        return accountRepository.save(account);
    }


    @Override
    public List<Account> getAccountDetailsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }


    @Override
    public Account getAccountById(Long id) {
         return accountRepository.findById(id)
                 .orElseThrow(()-> new ResourceNotFoundException("Account not found"));

    }


    @Override
    public void closeAccount(String accountNumber) {


        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account does not exist"));

        if (account.getStatus() == Status.CLOSED){
            throw new InvalidAccountOperationException("Account has already been closed.");
        }

        account.setStatus(Status.CLOSED);

        accountRepository.save(account);
    }


    @Override
    public Account getDetailsByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(()-> new ResourceNotFoundException("Account not found"));
    }
    @Override
    @Transactional
    public Account creditAccount(
            Long accountId,
            BigDecimal amount,
            String currency,
            String transactionReference) {

        // Validate the amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAccountOperationException("Amount must be greater than zero");
        }

        // Check whether this operation was already processed
        var existingOperation = accountOperationRepository
                .findByTransactionReferenceAndAccountIdAndOperationType(
                        transactionReference,
                        accountId,
                        AccountOperationType.CREDIT
                );

        if (existingOperation.isPresent()) {
            return getAccountById(accountId);
        }

        // Retrieve account with a write lock
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Validate account status
        if (account.getStatus() != Status.ACTIVE) {
            throw new InvalidAccountOperationException("Account is not active");
        }

        // Validate currency
        if (!account.getCurrency().equalsIgnoreCase(currency)) {
            throw new InvalidAccountOperationException("Currency mismatch");
        }

        // Update balance
        account.setAccountBalance(
                account.getAccountBalance().add(amount)
        );

        accountRepository.save(account);

        // Record operation
        AccountOperation operation = new AccountOperation();

        operation.setTransactionReference(transactionReference);
        operation.setAccountId(accountId);
        operation.setOperationType(AccountOperationType.CREDIT);
        operation.setAmount(amount);
        operation.setCurrency(currency);

        accountOperationRepository.save(operation);

        return account;
    }
    @Override
    @Transactional
    public Account debitAccount(
            Long accountId,
            BigDecimal amount,
            String currency,
            String transactionReference) {

        // Validate amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAccountOperationException("Amount must be greater than zero");
        }

        // Check for duplicate operation
        var existingOperation = accountOperationRepository
                .findByTransactionReferenceAndAccountIdAndOperationType(
                        transactionReference,
                        accountId,
                        AccountOperationType.DEBIT
                );

        if (existingOperation.isPresent()) {
            return getAccountById(accountId);
        }

        // Retrieve account with write lock
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Validate account status
        if (account.getStatus() != Status.ACTIVE) {
            throw new InvalidAccountOperationException("Account is not active");
        }

        // Validate currency
        if (!account.getCurrency().equalsIgnoreCase(currency)) {
            throw new InvalidAccountOperationException("Currency mismatch");
        }

        // Check available balance
        if (account.getAccountBalance().compareTo(amount) < 0) {
            throw new InvalidAccountOperationException("Insufficient account balance");
        }

        // Deduct balance
        account.setAccountBalance(
                account.getAccountBalance().subtract(amount)
        );

        accountRepository.save(account);

        // Record operation
        AccountOperation operation = new AccountOperation();

        operation.setTransactionReference(transactionReference);
        operation.setAccountId(accountId);
        operation.setOperationType(AccountOperationType.DEBIT);
        operation.setAmount(amount);
        operation.setCurrency(currency);

        accountOperationRepository.save(operation);

        return account;
    }


    @Override
    @Transactional
    public Account reverseDebit(
            Long accountId,
            BigDecimal amount,
            String currency,
            String transactionReference
    ) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAccountOperationException(
                    "Reversal amount must be greater than zero"
            );
        }

        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));

        // Check whether this reversal has already been processed
        boolean alreadyReversed = accountOperationRepository
                .existsByTransactionReferenceAndAccountIdAndOperationType(
                        transactionReference,
                        accountId,
                        AccountOperationType.REVERSAL_CREDIT
                );

        if (alreadyReversed) {
            return account;
        }

        // A reversal is only valid if the original debit exists
        boolean originalDebitExists = accountOperationRepository
                .existsByTransactionReferenceAndAccountIdAndOperationType(
                        transactionReference,
                        accountId,
                        AccountOperationType.DEBIT
                );

        if (!originalDebitExists) {
            throw new InvalidAccountOperationException(
                    "Original debit operation not found"
            );
        }

        if (!account.getCurrency().equalsIgnoreCase(currency)) {
            throw new InvalidAccountOperationException("Currency mismatch");
        }

        // Restore the debited amount
        account.setAccountBalance(
                account.getAccountBalance().add(amount)
        );

        accountRepository.save(account);

        // Record the compensation separately
        AccountOperation reversal = new AccountOperation();
        reversal.setTransactionReference(transactionReference);
        reversal.setAccountId(accountId);
        reversal.setOperationType(AccountOperationType.REVERSAL_CREDIT);
        reversal.setAmount(amount);
        reversal.setCurrency(currency);

        accountOperationRepository.save(reversal);

        return account;
    }

}
