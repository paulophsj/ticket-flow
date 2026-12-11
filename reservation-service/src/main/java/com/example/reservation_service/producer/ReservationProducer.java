package com.example.reservation_service.producer;

import com.example.reservation_service.configuration.kafka.KafkaTopicConfig;
import com.example.reservation_service.dto.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationProducer {
    private final KafkaTemplate<String, ReservationResponse> kafkaTemplate;

    public void publish(ReservationResponse response){
        kafkaTemplate.send(KafkaTopicConfig.RESERVATION_TOPIC, response.id().toString(), response);
    }
}
