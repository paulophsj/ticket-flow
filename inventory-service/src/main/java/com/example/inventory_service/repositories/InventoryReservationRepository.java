package com.example.inventory_service.repositories;

import com.example.inventory_service.model.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {
}
