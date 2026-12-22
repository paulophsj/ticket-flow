package com.example.ticket_notification_service.dto;

import com.example.ticket_notification_service.enums.ReservationStatus;

import java.util.UUID;

public record ReservationStatusChangedMessage(
        UUID reservationId,
        String customerEmail,
        Integer quantity,
        ReservationStatus status
) {
}
