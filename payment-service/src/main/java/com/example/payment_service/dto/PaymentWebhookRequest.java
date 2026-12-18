package com.example.payment_service.dto;

import com.example.payment_service.enums.PaymentStatus;

import java.util.UUID;

public record PaymentWebhookRequest(
        UUID paymentId,
        PaymentStatus status
) {
}
