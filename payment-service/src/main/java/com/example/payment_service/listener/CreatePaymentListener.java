package com.example.payment_service.listener;

import com.example.payment_service.configuration.kafka.KafkaTopicConfig;
import com.example.payment_service.dto.InventoryReservationMessage;
import com.example.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreatePaymentListener {
    private final PaymentService paymentService;

    @KafkaListener(
            topics = KafkaTopicConfig.INVENTORY_RESERVATION_TOPIC,
            properties = "spring.json.value.default.type=com.example.payment_service.dto.InventoryReservationMessage"
    )
    public void onInventoryReservation(InventoryReservationMessage message){
        switch (message.status()) {
            case RESERVED -> paymentService.create(message);
            case CHANGED -> paymentService.changeAmount(message);
            case RELEASED, EXPIRED -> paymentService.release(message);
        }
    }
}
