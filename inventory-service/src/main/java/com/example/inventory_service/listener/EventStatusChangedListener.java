package com.example.inventory_service.listener;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.EventStatusChangedMessage;
import com.example.inventory_service.service.PublishedEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventStatusChangedListener {
    private final PublishedEventService publishedEventService;

    @KafkaListener(
            topics = KafkaTopicConfig.EVENT_TOPIC,
            properties = "spring.json.value.default.type=com.example.inventory_service.dto.EventStatusChangedMessage"
    )
    public void onEventStatusChanged(EventStatusChangedMessage message) {
        switch (message.status()) {
            case PUBLISHED -> publishedEventService.publish(message.id());
            case CANCELLED -> publishedEventService.cancel(message.id());
            default -> { }
        }
    }
}
