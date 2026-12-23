package com.example.reservation_service.model;

import com.example.reservation_service.dto.ChangeReservationRequest;
import com.example.reservation_service.model.base.AuditingEntity;
import com.example.reservation_service.enums.ReservationStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.Instant;
import java.util.UUID;

@Entity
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

    public void release() {
        if (status != ReservationStatus.RESERVED
                && status != ReservationStatus.CHANGE_REQUESTED
                && status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException("Only RESERVED, CHANGE_REQUESTED or CONFIRMED reservations can be released");
        }
        this.status = ReservationStatus.CANCELLED;
    }

    public void expirePending() {
        requireStatus(ReservationStatus.PENDING, "expired");
        this.status = ReservationStatus.EXPIRED;
    }

    public void expire() {
        requireReservedOrChanging("expired");
        this.status = ReservationStatus.EXPIRED;
    }

    public void change(ChangeReservationRequest reservationRequest) {
        requireStatus(ReservationStatus.RESERVED, "changed");
        this.quantity = reservationRequest.quantity();
        this.status = ReservationStatus.CHANGE_REQUESTED;
    }

    public void changeAccepted(){
        requireStatus(ReservationStatus.CHANGE_REQUESTED, "accepted changed");
        this.status = ReservationStatus.RESERVED;
    }

    public void changeRejected(Integer quantity){
        requireStatus(ReservationStatus.CHANGE_REQUESTED, "rejected changed");
        this.quantity = quantity;
        this.status = ReservationStatus.RESERVED;
    }

    private void requireReservedOrChanging(String action) {
        if (this.status != ReservationStatus.CHANGE_REQUESTED) {
            requireStatus(ReservationStatus.RESERVED, action);
        }
    }

    private void requireStatus(ReservationStatus expected, String action) {
        if (this.status != expected) {
            throw new IllegalStateException("Only " + expected + " reservations can be " + action);
        }
    }
}
