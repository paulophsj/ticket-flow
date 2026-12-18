package com.example.payment_service.configuration.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String PAYMENT_LIFECYCLE_EVENTS = "payment-lifecycle-events";
    public static final String INVENTORY_RESERVATION_TOPIC = "inventory-reservation-events";



    @Bean
    public NewTopic paymentTopic(){
        return TopicBuilder.name(PAYMENT_LIFECYCLE_EVENTS)
                .replicas(1)
                .partitions(3)
                .build();
    }
}
