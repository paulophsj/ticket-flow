package com.example.inventory_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record CreateInventoryReservationRequest(
        @NotNull UUID reservationId,
        @NotNull UUID ticketInventoryId,
        @NotNull @Positive Integer quantity
) {}