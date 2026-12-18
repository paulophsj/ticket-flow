package com.example.inventory_service.dto;

import com.example.inventory_service.enums.InventoryReservationStatus;

import com.example.inventory_service.model.InventoryReservation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record InventoryReservationResponse(
        UUID reservationId,
        UUID ticketInventoryId,
        int quantity,
        BigDecimal amount,
        InventoryReservationStatus status,
        Instant expiresAt
) {
    public InventoryReservationResponse(InventoryReservation reservation) {
        this(
                reservation.getReservationId(),
                reservation.getTicketInventory().getId(),
                reservation.getQuantity(),
                reservation.getAmount(),
                InventoryReservationStatus.valueOf(reservation.getStatus().name()),
                reservation.getExpiresAt()
        );
    }

    public static InventoryReservationResponse rejected(ReservationRequestedMessage request) {
        return new InventoryReservationResponse(
                request.reservationId(),
                request.ticketInventoryId(),
                request.quantity(),
                null,
                InventoryReservationStatus.REJECTED,
                null
        );
    }

    public static InventoryReservationResponse changeRejected(InventoryReservation reservation) {
        return new InventoryReservationResponse(
                reservation.getReservationId(),
                reservation.getTicketInventory().getId(),
                reservation.getQuantity(),
                reservation.getAmount(),
                InventoryReservationStatus.CHANGE_REJECTED,
                reservation.getExpiresAt());
    }

    public static InventoryReservationResponse changed(InventoryReservation reservation) {
        return new InventoryReservationResponse(
                reservation.getReservationId(),
                reservation.getTicketInventory().getId(),
                reservation.getQuantity(),
                reservation.getAmount(),
                InventoryReservationStatus.CHANGED,
                reservation.getExpiresAt());
    }
}