package com.example.inventory_service.dto;

import com.example.inventory_service.enums.ReservationLifecycleStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public record ReservationRequestedMessage(
        @NotNull UUID reservationId,
        @NotNull UUID ticketInventoryId,
        @NotNull @Positive Integer quantity,
        @NotNull ReservationLifecycleStatus status
) {}