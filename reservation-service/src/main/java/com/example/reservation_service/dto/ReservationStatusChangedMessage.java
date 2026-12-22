package com.example.reservation_service.dto;

import com.example.reservation_service.enums.ReservationStatus;
import com.example.reservation_service.model.Reservation;

import java.util.UUID;

public record ReservationStatusChangedMessage(
        UUID reservationId,
        String customerEmail,
        Integer quantity,
        ReservationStatus status
) {
    public ReservationStatusChangedMessage(Reservation reservation) {
        this(
                reservation.getId(),
                reservation.getCustomerEmail(),
                reservation.getQuantity(),
                reservation.getStatus()
        );
    }
}
