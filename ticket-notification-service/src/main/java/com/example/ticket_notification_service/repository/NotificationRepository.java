package com.example.ticket_notification_service.repository;

import com.example.ticket_notification_service.enums.ReservationStatus;
import com.example.ticket_notification_service.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    boolean existsByReservationIdAndStatus(UUID reservationId, ReservationStatus status);
}
