package com.example.inventory_service.repository;

import com.example.inventory_service.enums.ReservationStatus;
import com.example.inventory_service.model.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {
    Optional<InventoryReservation> findByReservationIdAndStatus(UUID reservationId, ReservationStatus status);
    List<InventoryReservation> findByTicketInventoryPublishedEventEventIdAndStatusIn(
            UUID eventId, List<ReservationStatus> statuses);
    List<InventoryReservation> findByStatusAndExpiresAtBefore(ReservationStatus status, Instant now);
}
