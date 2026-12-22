package com.example.ticket_notification_service.configuration.kafka;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaErrorConfig {

    @Bean
    public DefaultErrorHandler errorHandler() {
        DefaultErrorHandler handler = new DefaultErrorHandler(new FixedBackOff(2000L, 5));
        handler.addNotRetryableExceptions(
                IllegalStateException.class,
                IllegalArgumentException.class,
                DataIntegrityViolationException.class
        );
        return handler;
    }
}
