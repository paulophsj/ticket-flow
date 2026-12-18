package com.example.payment_service.producer;

import com.example.payment_service.configuration.kafka.KafkaTopicConfig;
import com.example.payment_service.dto.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class PaymentProducer {
    private final KafkaTemplate<String, PaymentResponse> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publish(PaymentResponse payment){
        kafkaTemplate.send(KafkaTopicConfig.PAYMENT_LIFECYCLE_EVENTS, payment.paymentId().toString(), payment);
    }
}
