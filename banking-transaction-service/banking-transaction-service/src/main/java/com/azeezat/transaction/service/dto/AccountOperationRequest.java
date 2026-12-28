package com.azeezat.transaction.service.dto;

import java.math.BigDecimal;

public class AccountOperationRequest {

    private BigDecimal amount;
    private String currency;
    private String transactionReference;

    public AccountOperationRequest() {
    }

    public AccountOperationRequest(BigDecimal amount, String currency, String transactionReference) {
        this.amount = amount;
        this.currency = currency;
        this.transactionReference = transactionReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }
}