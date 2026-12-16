package com.example.inventory_service.dto;

import com.example.inventory_service.enums.InventoryReservationStatus;

import com.example.inventory_service.model.InventoryReservation;
import java.time.Instant;
import java.util.UUID;

public record InventoryReservationResponse(
        UUID reservationId,
        UUID ticketInventoryId,
        int quantity,
        InventoryReservationStatus status,
        Instant expiresAt
) {
    public InventoryReservationResponse(InventoryReservation reservation) {
        this(
                reservation.getReservationId(),
                reservation.getTicketInventory().getId(),
                reservation.getQuantity(),
                InventoryReservationStatus.valueOf(reservation.getStatus().name()),
                reservation.getExpiresAt()
        );
    }

    public static InventoryReservationResponse rejected(ReservationRequestedMessage request) {
        return new InventoryReservationResponse(
                request.reservationId(),
                request.ticketInventoryId(),
                request.quantity(),
                InventoryReservationStatus.REJECTED,
                null
        );
    }

    public static InventoryReservationResponse changeRejected(InventoryReservation reservation) {
        return new InventoryReservationResponse(
                reservation.getReservationId(),
                reservation.getTicketInventory().getId(),
                reservation.getQuantity(),
                InventoryReservationStatus.CHANGE_REJECTED,
                reservation.getExpiresAt());
    }

    public static InventoryReservationResponse changed(InventoryReservation reservation) {
        return new InventoryReservationResponse(
                reservation.getReservationId(),
                reservation.getTicketInventory().getId(),
                reservation.getQuantity(),
                InventoryReservationStatus.CHANGED,
                reservation.getExpiresAt());
    }
}