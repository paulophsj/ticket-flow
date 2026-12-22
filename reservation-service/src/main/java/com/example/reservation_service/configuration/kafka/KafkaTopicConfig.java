package com.example.reservation_service.configuration.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String RESERVATION_TOPIC = "reservation-lifecycle-events";
    public static final String INVENTORY_RESERVATION_TOPIC = "inventory-reservation-events";
    public static final String RESERVATION_STATUS_TOPIC = "reservation-status-events";

    @Bean
    public NewTopic reservationTopic(){
        return TopicBuilder
                .name(RESERVATION_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic reservationStatusTopic(){
        return TopicBuilder
                .name(RESERVATION_STATUS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
