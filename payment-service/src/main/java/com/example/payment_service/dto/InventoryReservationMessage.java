package com.example.payment_service.dto;

import com.example.payment_service.enums.InventoryReservationStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record InventoryReservationMessage(
        UUID reservationId,
        BigDecimal amount,
        InventoryReservationStatus status
) {
}
