package com.example.ticket_notification_service.listener;

import com.example.ticket_notification_service.configuration.kafka.KafkaTopicConfig;
import com.example.ticket_notification_service.dto.ReservationStatusChangedMessage;
import com.example.ticket_notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationStatusChangedListener {
    private final NotificationService notificationService;

    @KafkaListener(
            topics = KafkaTopicConfig.RESERVATION_STATUS_TOPIC,
            properties = "spring.json.value.default.type=com.example.ticket_notification_service.dto.ReservationStatusChangedMessage"
    )
    public void onReservationStatusChanged(ReservationStatusChangedMessage message) {
        switch (message.status()) {
            case RESERVED, REJECTED, CONFIRMED, CANCELLED, EXPIRED -> notificationService.notify(message);
            default -> { }
        }
    }
}
