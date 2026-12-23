package com.example.inventory_service.repository;

import com.example.inventory_service.model.TicketInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TicketInventoryRepository extends JpaRepository<TicketInventory, UUID> {
    List<TicketInventory> findByPublishedEventEventId(UUID eventId);
}
