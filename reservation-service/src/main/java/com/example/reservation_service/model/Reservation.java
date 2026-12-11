package com.example.reservation_service.model;

import com.example.reservation_service.model.base.AuditingEntity;
import com.example.reservation_service.enums.ReservationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.Instant;
import java.util.UUID;

@Getter
@Table(name = "reservations")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation extends AuditingEntity {

    @Column(nullable = false, name = "ticket_inventory_id")
    private UUID ticketInventoryId;

    @Column(nullable = false, name = "customer_email")
    private String customerEmail;

    @Column(nullable = false, name = "quantity")
    private Integer quantity;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    private ReservationStatus status = ReservationStatus.PENDING;

    @Column(name = "expires_at")
    private Instant expiresAt;

    public Reservation(
            UUID ticketInventoryId,
            String customerEmail,
            Integer quantity
    ) {
        if (ticketInventoryId == null) {
            throw new IllegalArgumentException("Ticket inventory id is required");
        }
        if (customerEmail == null || customerEmail.isBlank()) {
            throw new IllegalArgumentException("Customer email is required");
        }
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.ticketInventoryId = ticketInventoryId;
        this.customerEmail = customerEmail;
        this.quantity = quantity;
    }

    public void reserve(Instant expiresAt) {
        requireStatus(ReservationStatus.PENDING, "reserved");
        if (expiresAt == null) {
            throw new IllegalArgumentException("Expiration is required");
        }
        this.expiresAt = expiresAt;
        this.status = ReservationStatus.RESERVED;
    }

    public void reject() {
        requireStatus(ReservationStatus.PENDING, "rejected");
        this.status = ReservationStatus.REJECTED;
    }

    public void confirm() {
        requireStatus(ReservationStatus.RESERVED, "confirmed");
        this.status = ReservationStatus.CONFIRMED;
    }

    public void cancel() {
        requireStatus(ReservationStatus.RESERVED, "cancelled");
        this.status = ReservationStatus.CANCELLED;
    }

    public void expire() {
        requireStatus(ReservationStatus.RESERVED, "expired");
        this.status = ReservationStatus.EXPIRED;
    }

    private void requireStatus(ReservationStatus expected, String action) {
        if (this.status != expected) {
            throw new IllegalStateException("Only " + expected + " reservations can be " + action);
        }
    }
}
