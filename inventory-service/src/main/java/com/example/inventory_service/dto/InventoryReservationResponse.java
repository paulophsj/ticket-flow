package com.example.inventory_service.dto;

import com.example.inventory_service.enums.ReservationStatus;
import com.example.inventory_service.model.InventoryReservation;
import java.time.Instant;
import java.util.UUID;

public record InventoryReservationResponse(
        UUID reservationId,
        UUID ticketInventoryId,
        int quantity,
        ReservationStatus status,
        Instant expiresAt
) {
    public InventoryReservationResponse(InventoryReservation reservation) {
        this(
                reservation.getReservationId(),
                reservation.getTicketInventory().getId(),
                reservation.getQuantity(),
                reservation.getStatus(),
                reservation.getExpiresAt()
        );
    }
}