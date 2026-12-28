package com.azeezat.transaction.service.event;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class TransactionEventProducer {

    private final KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    @Value("${app.kafka.transaction-topic}")
    private String topic;

    public TransactionEventProducer(
            KafkaTemplate<String, TransactionEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishTransactionCompletedEvent(TransactionEvent event) {

        kafkaTemplate.send(topic, event.transactionReference(), event)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        System.err.println(
                                "Failed to publish transaction event: "
                                        + exception.getMessage()
                        );
                    } else {
                        System.out.println(
                                "Transaction event published: "
                                        + event.transactionReference()
                        );
                    }
                });
    }
}