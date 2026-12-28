package com.azeezat.transaction.service.client;

import com.azeezat.transaction.service.dto.AccountOperationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "account-service",
        url = "${services.account.url}"
)
public interface AccountServiceClient {

    @PostMapping("/api/account/{accountId}/credit")
    void creditAccount(
            @PathVariable("accountId") Long accountId,
            @RequestBody AccountOperationRequest request
    );

    @PostMapping("/api/account/{accountId}/debit")
    void debitAccount(
            @PathVariable("accountId") Long accountId,
            @RequestBody AccountOperationRequest request
    );


    @PostMapping("/api/account/{accountId}/reverse-debit")
    void reverseDebitAccount(
            @PathVariable("accountId") Long accountId,
            @RequestBody AccountOperationRequest request
    );

}