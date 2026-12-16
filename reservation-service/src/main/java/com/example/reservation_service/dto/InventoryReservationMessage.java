package com.example.reservation_service.dto;

import com.example.reservation_service.enums.InventoryReservationStatus;

import java.time.Instant;
import java.util.UUID;

public record InventoryReservationMessage(
        UUID reservationId,
        UUID ticketInventoryId,
        Integer quantity,
        InventoryReservationStatus status,
        Instant expiresAt
) {
}