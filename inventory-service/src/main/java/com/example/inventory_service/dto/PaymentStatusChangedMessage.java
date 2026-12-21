package com.example.inventory_service.dto;

import com.example.inventory_service.enums.PaymentStatus;

import java.util.UUID;

public record PaymentStatusChangedMessage(
        UUID reservationId,
        PaymentStatus status
) {
}
