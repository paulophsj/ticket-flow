package com.example.reservation_service.repository;

import com.example.reservation_service.enums.ReservationStatus;
import com.example.reservation_service.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, UUID> {
    List<Reservation> findByStatusAndCreatedAtBefore(ReservationStatus status, Instant createdAt);
}
