package com.example.inventory_service.repository;

import com.example.inventory_service.model.PublishedEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PublishedEventRepository extends JpaRepository<PublishedEvent, UUID> {
}
