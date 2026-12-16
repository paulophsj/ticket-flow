package com.example.event_service.producer;

import com.example.event_service.configuration.KafkaTopicConfig;
import com.example.event_service.dto.EventResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class EventProducer {
    private final KafkaTemplate<String, EventResponse> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(EventResponse response){
        kafkaTemplate.send(KafkaTopicConfig.EVENT_TOPIC, response.id().toString(), response);
    }
}
