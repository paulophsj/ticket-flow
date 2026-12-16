package com.example.reservation_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ChangeReservationRequest(
        @NotNull UUID ticketInventoryId,
        @NotNull @Positive Integer quantity
) {}