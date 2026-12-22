package com.example.inventory_service.model;

import com.example.inventory_service.enums.ReservationStatus;
import com.example.inventory_service.model.base.AuditingEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

@Entity
@Table(name = "inventory_reservations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryReservation extends AuditingEntity {

    @Column(name = "reservation_id", nullable = false, unique = true)
    private UUID reservationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_inventory_id", nullable = false)
    private TicketInventory ticketInventory;

    @Column(name = "quantity", nullable = false)
    private int quantity;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", nullable = false, columnDefinition = "reservation_status")
    private ReservationStatus status;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public InventoryReservation(UUID reservationId, TicketInventory ticketInventory, int quantity, Instant expiresAt, Instant now) {
        if (reservationId == null) {
            throw new IllegalArgumentException("Reservation id is required");
        }
        if (ticketInventory == null) {
            throw new IllegalArgumentException("Ticket inventory is required");
        }
        if (expiresAt == null || !expiresAt.isAfter(now)) {
            throw new IllegalArgumentException("Expiration must be in the future");
        }
        ticketInventory.reserve(quantity);
        this.reservationId = reservationId;
        this.ticketInventory = ticketInventory;
        this.quantity = quantity;
        this.status = ReservationStatus.RESERVED;
        this.expiresAt = expiresAt;
    }

    public void confirm(Instant now) {
        requireReserved("confirmed");
        if (isExpired(now)) {
            throw new IllegalStateException("Expired reservations cannot be confirmed");
        }
        ticketInventory.confirm(quantity);
        status = ReservationStatus.CONFIRMED;
    }

    public void release() {
        switch (status) {
            case RESERVED -> ticketInventory.release(quantity);
            case CONFIRMED -> ticketInventory.refund(quantity);
            default -> throw new IllegalStateException("Only RESERVED or CONFIRMED reservations can be released");
        }
        status = ReservationStatus.RELEASED;
    }

    public void expire(Instant now) {
        requireReserved("expired");
        if (!isExpired(now)) {
            throw new IllegalStateException("Reservation has not expired yet");
        }
        ticketInventory.release(quantity);
        status = ReservationStatus.EXPIRED;
    }

    public boolean canChangeQuantity(int newQuantity){
        return ticketInventory.getAvailableQuantity() + quantity >= newQuantity;
    }

    public void changeQuantity(int newQuantity){
        requireReserved("changed");
        ticketInventory.release(quantity);
        ticketInventory.reserve(newQuantity);
        this.quantity = newQuantity;
    }

    public BigDecimal getAmount() {
        return ticketInventory.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    private void requireReserved(String action) {
        if (status != ReservationStatus.RESERVED) {
            throw new IllegalStateException("Only RESERVED reservations can be " + action);
        }
    }
}