package com.example.inventory_service.service;

import com.example.inventory_service.dto.CreateTicketInventoryRequest;
import com.example.inventory_service.dto.TicketInventoryResponse;
import com.example.inventory_service.model.PublishedEvent;
import com.example.inventory_service.model.TicketInventory;
import com.example.inventory_service.repository.PublishedEventRepository;
import com.example.inventory_service.repository.TicketInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketInventoryService {
    private final TicketInventoryRepository repository;
    private final ApplicationEventPublisher events;
    public final PublishedEventRepository publishedEventRepository;

    @Transactional
    public TicketInventoryResponse create(CreateTicketInventoryRequest request){
        PublishedEvent publishedEvent = publishedEventRepository.findById(request.eventId())
                .filter(event -> !event.isCancelled())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Event not found or not published"));

        TicketInventory inventory = new TicketInventory(
                publishedEvent,
                request.tierName(),
                request.totalQuantity(),
                request.price()
        );
        repository.save(inventory);

        TicketInventoryResponse response = new TicketInventoryResponse(inventory);
        events.publishEvent(response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<TicketInventoryResponse> findAll(){
        return repository.findAll().stream()
                .map(TicketInventoryResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketInventoryResponse> findByEventId(UUID eventId){
        return repository.findByPublishedEventEventId(eventId).stream()
                .map(TicketInventoryResponse::new)
                .toList();
    }
}
