package com.example.payment_service.model;

import com.example.payment_service.enums.PaymentStatus;
import com.example.payment_service.model.base.AuditingEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Getter
@Table(name = "payments")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment extends AuditingEntity {

    @Column(name = "reservation_id", nullable = false, unique = true, updatable = false)
    private UUID reservationId;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    public Payment(UUID reservationId, BigDecimal amount) {
        if (reservationId == null) {
            throw new IllegalArgumentException("Reservation id is required");
        }
        requireValidAmount(amount);
        this.reservationId = reservationId;
        this.amount = amount;
    }

    public void changeAmount(BigDecimal amount) {
        requireStatus(PaymentStatus.PENDING, "changed");
        requireValidAmount(amount);
        this.amount = amount;
    }

    public void approve() {
        requireStatus(PaymentStatus.PENDING, "approved");
        this.status = PaymentStatus.APPROVED;
    }

    public void decline() {
        requireStatus(PaymentStatus.PENDING, "declined");
        this.status = PaymentStatus.DECLINED;
    }

    public void cancel() {
        requireStatus(PaymentStatus.PENDING, "cancelled");
        this.status = PaymentStatus.CANCELLED;
    }

    public void refund() {
        requireStatus(PaymentStatus.APPROVED, "refunded");
        this.status = PaymentStatus.REFUNDED;
    }

    private void requireValidAmount(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("Amount must be zero or greater");
        }
    }

    private void requireStatus(PaymentStatus expected, String action) {
        if (this.status != expected) {
            throw new IllegalStateException("Only " + expected + " payments can be " + action);
        }
    }
}
