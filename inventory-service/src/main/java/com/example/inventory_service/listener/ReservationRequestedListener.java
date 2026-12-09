package com.example.inventory_service.listener;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.CreateInventoryReservationRequest;
import com.example.inventory_service.service.InventoryReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationRequestedListener {
    private final InventoryReservationService inventoryReservationService;

    @KafkaListener(topics = KafkaTopicConfig.RESERVATION_REQUESTED_TOPIC)
    public void onReservationRequested(CreateInventoryReservationRequest request){
        inventoryReservationService.create(request);
    }
}
