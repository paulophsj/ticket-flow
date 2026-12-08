package com.example.inventory_service.producer;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.TicketInventoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TicketInventoryProducer {

    private final KafkaTemplate<String, TicketInventoryResponse> kafkaTemplate;

    public void publish(TicketInventoryResponse inventory) {
        kafkaTemplate.send(KafkaTopicConfig.TICKET_INVENTORY_TOPIC, inventory.id().toString(), inventory);
    }
}