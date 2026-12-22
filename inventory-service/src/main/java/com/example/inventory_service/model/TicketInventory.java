package com.example.inventory_service.model;

import com.example.inventory_service.model.base.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

import lombok.*;

@Entity
@Table(name = "ticket_inventories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketInventory extends AuditingEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private PublishedEvent publishedEvent;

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

    public TicketInventory(PublishedEvent publishedEvent, String tierName, int totalQuantity, BigDecimal price) {
        if (publishedEvent == null) {
            throw new IllegalArgumentException("Published event is required");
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
        this.publishedEvent = publishedEvent;
        this.tierName = tierName;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
        this.reservedQuantity = 0;
        this.soldQuantity = 0;
        this.price = price;
    }

    public boolean canReserve(int quantity) {
        return quantity > 0 && availableQuantity >= quantity;
    }

    public void reserve(int quantity) {
        requirePositive(quantity);
        if (!canReserve(quantity)) {
            throw new IllegalStateException("Insufficient available tickets");
        }
        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void refund(int quantity) {
        requirePositive(quantity);
        if (soldQuantity < quantity) {
            throw new IllegalStateException("Insufficient sold tickets to refund");
        }
        soldQuantity -= quantity;
        availableQuantity += quantity;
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