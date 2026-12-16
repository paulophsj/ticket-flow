package com.example.reservation_service.listener;

import com.example.reservation_service.configuration.kafka.KafkaTopicConfig;
import com.example.reservation_service.dto.InventoryReservationMessage;
import com.example.reservation_service.services.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryReservationListener {
    private final ReservationService reservationService;

    @KafkaListener(
            topics = KafkaTopicConfig.INVENTORY_RESERVATION_TOPIC,
            properties = "spring.json.value.default.type=com.example.reservation_service.dto.InventoryReservationMessage"
    )
    public void onInventoryReservation(InventoryReservationMessage message) {
        switch (message.status()) {
            case RESERVED -> reservationService.reserve(message.reservationId(), message.expiresAt());
            case REJECTED -> reservationService.reject(message.reservationId());
            case RELEASED -> reservationService.release(message.reservationId());
            case EXPIRED -> reservationService.expired(message.reservationId());
            case CHANGED -> reservationService.changeAccepted(message.reservationId());
            case CHANGE_REJECTED -> reservationService.changeRejected(
                    message.reservationId(),
                    message.ticketInventoryId(),
                    message.quantity());
            default -> { }
        }
    }
}
