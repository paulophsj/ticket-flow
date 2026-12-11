package com.example.inventory_service.dto;

import java.util.UUID;

public record EventStatusChangedMessage(
        UUID id,
        String status
) {}