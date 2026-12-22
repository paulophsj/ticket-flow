package com.example.inventory_service.service;

import com.example.inventory_service.dto.InventoryReservationResponse;
import com.example.inventory_service.enums.ReservationStatus;
import com.example.inventory_service.model.PublishedEvent;
import com.example.inventory_service.repository.InventoryReservationRepository;
import com.example.inventory_service.repository.PublishedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublishedEventService {
    private final PublishedEventRepository eventRepository;
    private final InventoryReservationRepository reservationRepository;
    private final ApplicationEventPublisher events;

    @Transactional
    public void cancel(UUID eventId) {
        eventRepository.findById(eventId).ifPresent(PublishedEvent::cancel);

        reservationRepository
                .findByTicketInventoryPublishedEventEventIdAndStatusIn(eventId,
                        List.of(ReservationStatus.RESERVED, ReservationStatus.CONFIRMED))
                .forEach(reservation -> {
                    reservation.release();
                    events.publishEvent(new InventoryReservationResponse(reservation));
                });
    }

    @Transactional
    public void publish(UUID eventId) {
        eventRepository.save(new PublishedEvent(eventId));
    }
}
