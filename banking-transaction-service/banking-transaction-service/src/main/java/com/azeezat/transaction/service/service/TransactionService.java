package com.azeezat.transaction.service.service;

import com.azeezat.transaction.service.dto.*;

import java.util.List;

public interface TransactionService {

    TransactionResponse deposit(DepositRequest request);

    TransactionResponse withdraw(WithdrawalRequest request);

    TransactionResponse transfer(TransferRequest request);
    TransactionResponse getTransactionByReference(String reference);

    List<TransactionResponse> getAccountTransactions(Long accountId);
}