package com.example.ticket_notification_service.model;

import com.example.ticket_notification_service.enums.ReservationStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Table(name = "notifications")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "reservation_id", nullable = false, updatable = false)
    private UUID reservationId;

    @Column(name = "customer_email", nullable = false, updatable = false)
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, updatable = false)
    private ReservationStatus status;

    @Column(name = "sent_at", nullable = false, updatable = false)
    private Instant sentAt;

    public Notification(UUID reservationId, String customerEmail, ReservationStatus status) {
        this.reservationId = reservationId;
        this.customerEmail = customerEmail;
        this.status = status;
        this.sentAt = Instant.now();
    }
}
