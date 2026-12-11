package com.example.inventory_service.dto;

import com.example.inventory_service.model.TicketInventory;
import java.math.BigDecimal;
import java.util.UUID;

public record TicketInventoryResponse(
        UUID id,
        UUID eventId,
        String tierName,
        int totalQuantity,
        int availableQuantity,
        int reservedQuantity,
        int soldQuantity,
        BigDecimal price
) {
    public TicketInventoryResponse(TicketInventory inventory) {
        this(
                inventory.getId(),
                inventory.getPublishedEvent().getEventId(),
                inventory.getTierName(),
                inventory.getTotalQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getReservedQuantity(),
                inventory.getSoldQuantity(),
                inventory.getPrice()
        );
    }
}