package com.example.event_service.dto;

import com.example.event_service.enums.EventStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateEventRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 150, message = "Name must have at most 150 characters")
        String name,

        String description,

        @NotBlank(message = "Venue is required")
        @Size(max = 150, message = "Venue must have at most 150 characters")
        String venue,

        @NotBlank(message = "City is required")
        @Size(max = 100, message = "City must have at most 100 characters")
        String city,

        @NotNull(message = "StartsAt is required")
        @FutureOrPresent(message = "StartsAt must be now or in the future")
        Instant startsAt,

        EventStatus status
) {
}