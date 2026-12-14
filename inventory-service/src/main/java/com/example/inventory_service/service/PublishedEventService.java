package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryReservationResponse;
import com.example.inventory_service.enums.ReservationStatus;
import com.example.inventory_service.model.PublishedEvent;
import com.example.inventory_service.producer.InventoryReservationProducer;
import com.example.inventory_service.repository.InventoryReservationRepository;
import com.example.inventory_service.repository.PublishedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublishedEventService {
    private final PublishedEventRepository eventRepository;
    private final InventoryReservationRepository reservationRepository;
    private final InventoryReservationProducer producer;

    @Transactional
    public void cancel(UUID eventId) {
        eventRepository.findById(eventId).ifPresent(PublishedEvent::cancel);

        reservationRepository
                .findByTicketInventoryPublishedEventEventIdAndStatus(eventId, ReservationStatus.RESERVED)
                .forEach(reservation -> {
                    reservation.release();
                    producer.publish(new InventoryReservationResponse(reservation));
                });
    }

    @Transactional
    public void publish(UUID eventId) {
        eventRepository.save(new PublishedEvent(eventId));
    }
}
