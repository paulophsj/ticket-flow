package com.example.reservation_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ChangeReservationRequest(
        @NotNull @Positive Integer quantity
) {}