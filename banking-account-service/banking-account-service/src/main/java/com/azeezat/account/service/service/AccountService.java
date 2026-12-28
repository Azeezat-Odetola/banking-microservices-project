package com.azeezat.account.service.service;

import com.azeezat.account.service.dto.CreateRequest;
import com.azeezat.account.service.entity.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService  {
     Account createAccount(CreateRequest request);
     List<Account> getAccountDetailsByCustomerId(Long customerId);
     Account getAccountById(Long id);
     void closeAccount(String accountNumber);
     Account getDetailsByAccountNumber(String accountNumber);
     Account creditAccount(
             Long accountId,
             BigDecimal amount,
             String currency,
             String transactionReference
     );

     Account debitAccount(
             Long accountId,
             BigDecimal amount,
             String currency,
             String transactionReference
     );

     Account reverseDebit(
             Long accountId,
             BigDecimal amount,
             String currency,
             String transactionReference
     );
}
