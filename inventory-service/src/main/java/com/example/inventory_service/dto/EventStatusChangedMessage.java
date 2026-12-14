package com.example.inventory_service.dto;

import com.example.inventory_service.enums.EventStatus;

import java.util.UUID;

public record EventStatusChangedMessage(
        UUID id,
        EventStatus status
) {}