package com.azeezat.transaction.service.event;

import java.math.BigDecimal;

public record TransactionEvent(
        String eventType,
        String transactionReference,
        Long sourceAccountId,
        Long destinationAccountId,
        BigDecimal amount,
        String currency,
        String transactionType,
        String description,
        String occurredAt
) {}