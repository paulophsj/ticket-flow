package com.example.event_service.configuration;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    public static final String EVENT_TOPIC = "event-lifecycle-events";

    @Bean
    public NewTopic eventTopic(){
        return TopicBuilder.name(EVENT_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
