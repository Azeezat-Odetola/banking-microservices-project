
package com.azeezat.bankingnotificationservice.listener;

import com.azeezat.bankingnotificationservice.event.TransactionEvent;
import com.azeezat.bankingnotificationservice.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventListener {

    private static final Logger log =
            LoggerFactory.getLogger(TransactionEventListener.class);

    private final NotificationService notificationService;

    public TransactionEventListener(
            NotificationService notificationService
    ) {
        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = "${app.kafka.transaction-topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeTransactionEvent(TransactionEvent event) {

        log.info(
                "Received transaction event. Reference: {}",
                event.transactionReference()
        );

        notificationService.processTransactionEvent(event);

        log.info(
                "Transaction event processed. Reference: {}",
                event.transactionReference()
        );
    }
}
