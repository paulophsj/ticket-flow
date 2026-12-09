package com.example.inventory_service.service;

import com.example.inventory_service.dto.CreateTicketInventoryRequest;
import com.example.inventory_service.dto.TicketInventoryResponse;
import com.example.inventory_service.model.TicketInventory;
import com.example.inventory_service.producer.TicketInventoryProducer;
import com.example.inventory_service.repository.TicketInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketInventoryService {
    private final TicketInventoryRepository repository;
    private final TicketInventoryProducer producer;

    @Transactional
    public TicketInventoryResponse create(CreateTicketInventoryRequest request){
        TicketInventory inventory = new TicketInventory(
                request.eventId(),
                request.tierName(),
                request.totalQuantity(),
                request.price()
        );
        repository.save(inventory);

        TicketInventoryResponse response = new TicketInventoryResponse(inventory);
        producer.publish(response);
        return response;
    }
}
