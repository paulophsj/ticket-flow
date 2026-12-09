package com.example.inventory_service.services;

import com.example.inventory_service.dto.CreateReservationRequest;
import com.example.inventory_service.dto.ReservationResponse;
import com.example.inventory_service.model.InventoryReservation;
import com.example.inventory_service.model.TicketInventory;
import com.example.inventory_service.producer.InventoryReservationProducer;
import com.example.inventory_service.repositories.InventoryReservationRepository;
import com.example.inventory_service.repositories.TicketInventoryRepository;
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
    public ReservationResponse createReservation(CreateReservationRequest request){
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

        ReservationResponse response = new ReservationResponse(reservation);
        producer.publish(response);
        return response;
    }
}
