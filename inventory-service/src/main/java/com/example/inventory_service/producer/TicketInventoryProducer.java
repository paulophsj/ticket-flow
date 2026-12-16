package com.example.inventory_service.producer;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.TicketInventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class TicketInventoryProducer {

    private final KafkaTemplate<String, TicketInventoryResponse> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(TicketInventoryResponse inventory) {
        kafkaTemplate.send(KafkaTopicConfig.TICKET_INVENTORY_TOPIC, inventory.id().toString(), inventory);
    }
}