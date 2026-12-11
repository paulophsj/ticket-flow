package com.example.reservation_service.producer;

import com.example.reservation_service.configuration.kafka.KafkaTopicConfig;
import com.example.reservation_service.dto.ReservationRequestedMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationProducer {
    private final KafkaTemplate<String, ReservationRequestedMessage> kafkaTemplate;

    public void publish(ReservationRequestedMessage message){
        kafkaTemplate.send(KafkaTopicConfig.RESERVATION_TOPIC, message.reservationId().toString(), message);
    }
}
