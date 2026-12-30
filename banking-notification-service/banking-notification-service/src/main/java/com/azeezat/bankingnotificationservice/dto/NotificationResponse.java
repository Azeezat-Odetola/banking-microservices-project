
package com.azeezat.bankingnotificationservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long accountId,
        String transactionReference,
        String eventType,
        String title,
        String message,
        BigDecimal amount,
        String currency,
        boolean read,
        LocalDateTime createdAt
) {
}
