package com.azeezat.bankingauditservice.event;

import com.azeezat.bankingauditservice.service.AuditLogService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventConsumer {

    private final AuditLogService auditLogService;

    public TransactionEventConsumer(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @KafkaListener(
            topics = "${app.kafka.transaction-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeTransactionEvent(TransactionEvent event) {

        auditLogService.recordTransactionEvent(event);
    }
}