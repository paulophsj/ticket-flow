package com.example.inventory_service.producer;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryReservationProducer {

    private final KafkaTemplate<String, ReservationResponse> kafkaTemplate;

    public void publish(ReservationResponse reservation) {
        kafkaTemplate.send(KafkaTopicConfig.INVENTORY_RESERVATION_TOPIC, reservation.reservationId().toString(), reservation);
    }
}