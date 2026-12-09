package com.example.inventory_service.service;

import com.example.inventory_service.dto.CreateInventoryReservationRequest;
import com.example.inventory_service.dto.InventoryReservationResponse;
import com.example.inventory_service.model.InventoryReservation;
import com.example.inventory_service.model.TicketInventory;
import com.example.inventory_service.producer.InventoryReservationProducer;
import com.example.inventory_service.repository.InventoryReservationRepository;
import com.example.inventory_service.repository.TicketInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class InventoryReservationService {
    private final TicketInventoryRepository ticketInventoryRepository;
    private final InventoryReservationRepository reservationRepository;
    private final InventoryReservationProducer producer;

    @Transactional
    public InventoryReservationResponse create(CreateInventoryReservationRequest request){
        TicketInventory inventory = ticketInventoryRepository.findById(request.ticketInventoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory not found"));

        Instant now = Instant.now();

        InventoryReservation reservation = new InventoryReservation(
                request.reservationId(),
                inventory,
                request.quantity(),
                now.plus(Duration.ofMinutes(15)),
                now
        );
        reservationRepository.save(reservation);

        InventoryReservationResponse response = new InventoryReservationResponse(reservation);
        producer.publish(response);
        return response;
    }
}
