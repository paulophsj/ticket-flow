package com.example.reservation_service.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record CreateReservationReserveRequest(
        @NotNull(message = "Reservation id is required")
        UUID reservationId,

        @FutureOrPresent(message = "Expires at must be present or future")
        @NotNull(message = "Expires at is required")
        Instant expiresAt
){}
