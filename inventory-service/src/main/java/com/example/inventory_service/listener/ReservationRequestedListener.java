package com.example.inventory_service.listener;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.ReservationRequestedMessage;
import com.example.inventory_service.service.InventoryReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationRequestedListener {
    private final InventoryReservationService inventoryReservationService;

    @KafkaListener(
            topics = KafkaTopicConfig.RESERVATION_REQUESTED_TOPIC,
            properties = "spring.json.value.default.type=com.example.inventory_service.dto.ReservationRequestedMessage"
    )
    public void onReservationRequested(ReservationRequestedMessage request){
        switch (request.status()) {
            case PENDING -> inventoryReservationService.create(request);
            case CANCELLED -> inventoryReservationService.cancel(request.reservationId());
            case CHANGE_REQUESTED -> inventoryReservationService.change(request);
            default -> { }
        }
    }
}
