package com.example.reservation_service.dto;

import com.example.reservation_service.enums.ReservationStatus;
import com.example.reservation_service.model.Reservation;

import java.time.Instant;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        UUID ticketInventoryId,
        String customerEmail,
        Integer quantity,
        ReservationStatus status,
        Instant expiresAt
) {
    public ReservationResponse(Reservation reservation) {
        this(
                reservation.getId(),
                reservation.getTicketInventoryId(),
                reservation.getCustomerEmail(),
                reservation.getQuantity(),
                reservation.getStatus(),
                reservation.getExpiresAt()
        );
    }
}