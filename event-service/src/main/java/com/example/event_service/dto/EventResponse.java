package com.example.event_service.dto;

import com.example.event_service.enums.EventStatus;
import com.example.event_service.model.Event;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

public record EventResponse(
        UUID id,
        String name,
        String description,
        String venue,
        String city,
        Instant startsAt,
        EventStatus status
) implements Serializable {
    public EventResponse(Event event){
        this(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getVenue(),
                event.getCity(),
                event.getStartsAt(),
                event.getStatus()
        );
    }
}
