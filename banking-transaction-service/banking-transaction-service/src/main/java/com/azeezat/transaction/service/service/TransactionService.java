package com.azeezat.transaction.service.service;

import com.azeezat.transaction.service.dto.*;
import org.springframework.data.domain.Page;
import com.azeezat.transaction.service.entity.TransactionType;
import com.azeezat.transaction.service.entity.TransactionStatus;
public interface TransactionService {

    TransactionResponse deposit(DepositRequest request);

    TransactionResponse withdraw(WithdrawalRequest request);

    TransactionResponse transfer(TransferRequest request);
    TransactionResponse getTransactionByReference(String reference);


    Page<TransactionResponse> getAccountTransactions(
            Long accountId,
            TransactionType transactionType,
            TransactionStatus transactionStatus,
            int page,
            int size
    );

}