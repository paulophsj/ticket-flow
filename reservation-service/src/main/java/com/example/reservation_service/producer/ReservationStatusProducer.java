package com.example.reservation_service.producer;

import com.example.reservation_service.configuration.kafka.KafkaTopicConfig;
import com.example.reservation_service.dto.ReservationStatusChangedMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ReservationStatusProducer {
    private final KafkaTemplate<String, ReservationStatusChangedMessage> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(ReservationStatusChangedMessage message){
        kafkaTemplate.send(KafkaTopicConfig.RESERVATION_STATUS_TOPIC, message.reservationId().toString(), message);
    }
}
