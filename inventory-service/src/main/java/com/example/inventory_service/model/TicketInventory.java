package com.example.inventory_service.model;

import com.example.inventory_service.model.base.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

import lombok.*;

@Entity
@Table(name = "ticket_inventories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketInventory extends AuditingEntity {

    @Column(name = "event_id", nullable = false)
    private UUID eventId;

    @Column(name = "tier_name", nullable = false, length = 100)
    private String tierName;

    @Column(name = "total_quantity", nullable = false)
    private int totalQuantity;

    @Column(name = "available_quantity", nullable = false)
    private int availableQuantity;

    @Column(name = "reserved_quantity", nullable = false)
    private int reservedQuantity;

    @Column(name = "sold_quantity", nullable = false)
    private int soldQuantity;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public TicketInventory(UUID eventId, String tierName, int totalQuantity, BigDecimal price) {
        if (eventId == null) {
            throw new IllegalArgumentException("Event id is required");
        }
        if (tierName == null || tierName.isBlank()) {
            throw new IllegalArgumentException("Tier name is required");
        }
        if (totalQuantity < 0) {
            throw new IllegalArgumentException("Total quantity must be zero or greater");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be zero or greater");
        }
        this.eventId = eventId;
        this.tierName = tierName;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
        this.reservedQuantity = 0;
        this.soldQuantity = 0;
        this.price = price;
    }

    public void reserve(int quantity) {
        requirePositive(quantity);
        if (availableQuantity < quantity) {
            throw new IllegalStateException("Insufficient available tickets");
        }
        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void confirm(int quantity) {
        requirePositive(quantity);
        if (reservedQuantity < quantity) {
            throw new IllegalStateException("Insufficient reserved tickets to confirm");
        }
        reservedQuantity -= quantity;
        soldQuantity += quantity;
    }

    public void release(int quantity) {
        requirePositive(quantity);
        if (reservedQuantity < quantity) {
            throw new IllegalStateException("Insufficient reserved tickets to release");
        }
        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }

    private void requirePositive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }
}