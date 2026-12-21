package com.example.inventory_service.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String TICKET_INVENTORY_TOPIC = "ticket-inventory-events";
    public static final String INVENTORY_RESERVATION_TOPIC = "inventory-reservation-events";
    public static final String RESERVATION_REQUESTED_TOPIC = "reservation-lifecycle-events";
    public static final String EVENT_TOPIC = "event-lifecycle-events";
    public static final String PAYMENT_TOPIC = "payment-lifecycle-events";

    @Bean
    public NewTopic ticketInventoryTopic() {
        return TopicBuilder.name(TICKET_INVENTORY_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic inventoryReservationTopic() {
        return TopicBuilder.name(INVENTORY_RESERVATION_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}