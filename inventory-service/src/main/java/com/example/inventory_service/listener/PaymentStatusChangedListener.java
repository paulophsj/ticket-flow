package com.example.inventory_service.listener;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.PaymentStatusChangedMessage;
import com.example.inventory_service.service.InventoryReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentStatusChangedListener {
    private final InventoryReservationService inventoryReservationService;

    @KafkaListener(
            topics = KafkaTopicConfig.PAYMENT_TOPIC,
            properties = "spring.json.value.default.type=com.example.inventory_service.dto.PaymentStatusChangedMessage"
    )
    public void onPaymentStatusChanged(PaymentStatusChangedMessage message) {
        switch (message.status()) {
            case APPROVED -> inventoryReservationService.confirm(message.reservationId());
            case DECLINED -> inventoryReservationService.cancel(message.reservationId());
            default -> { }
        }
    }
}
