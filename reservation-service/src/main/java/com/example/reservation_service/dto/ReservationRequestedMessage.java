package com.example.reservation_service.dto;

import com.example.reservation_service.enums.ReservationStatus;
import com.example.reservation_service.model.Reservation;

import java.util.UUID;

public record ReservationRequestedMessage(
        UUID reservationId,
        UUID ticketInventoryId,
        Integer quantity,
        ReservationStatus status
) {
    public ReservationRequestedMessage(Reservation reservation) {
        this(
                reservation.getId(),
                reservation.getTicketInventoryId(),
                reservation.getQuantity(),
                reservation.getStatus()
        );
    }
}
