package com.example.payment_service.dto;

import com.example.payment_service.enums.PaymentStatus;
import com.example.payment_service.model.Payment;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentResponse(
        UUID paymentId,
        UUID reservationId,
        BigDecimal amount,
        PaymentStatus status
) {
    public PaymentResponse(Payment payment) {
        this(
                payment.getId(),
                payment.getReservationId(),
                payment.getAmount(),
                payment.getStatus()
        );
    }
}
