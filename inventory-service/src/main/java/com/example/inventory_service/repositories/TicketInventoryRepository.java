package com.example.inventory_service.repositories;

import com.example.inventory_service.model.TicketInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TicketInventoryRepository extends JpaRepository<TicketInventory, UUID> {
}
