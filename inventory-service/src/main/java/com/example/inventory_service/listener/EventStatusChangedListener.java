package com.example.inventory_service.listener;

import com.example.inventory_service.configuration.KafkaTopicConfig;
import com.example.inventory_service.dto.EventStatusChangedMessage;
import com.example.inventory_service.model.PublishedEvent;
import com.example.inventory_service.repository.PublishedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventStatusChangedListener {
    private final PublishedEventRepository publishedEventRepository;

    @KafkaListener(
            topics = KafkaTopicConfig.EVENT_TOPIC,
            properties = "spring.json.value.default.type=com.example.inventory_service.dto.EventStatusChangedMessage"
    )
    public void onEventStatusChanged(EventStatusChangedMessage message) {
        switch (message.status()) {
            case "PUBLISHED" -> publishedEventRepository.save(new PublishedEvent(message.id()));
            case "CANCELLED" -> publishedEventRepository.findById(message.id()).ifPresent(event -> {
                event.cancel();
                publishedEventRepository.save(event);
            });
            default -> { }
        }
    }
}
