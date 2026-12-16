package com.example.inventory_service.producer;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.InventoryReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class InventoryReservationProducer {

    private final KafkaTemplate<String, InventoryReservationResponse> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(InventoryReservationResponse reservation) {
        kafkaTemplate.send(KafkaTopicConfig.INVENTORY_RESERVATION_TOPIC, reservation.reservationId().toString(), reservation);
    }
}