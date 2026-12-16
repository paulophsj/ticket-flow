package com.example.inventory_service.service;

import com.example.inventory_service.dto.ReservationRequestedMessage;
import com.example.inventory_service.dto.InventoryReservationResponse;
import com.example.inventory_service.enums.ReservationStatus;
import com.example.inventory_service.model.InventoryReservation;
import com.example.inventory_service.model.TicketInventory;
import com.example.inventory_service.producer.InventoryReservationProducer;
import com.example.inventory_service.repository.InventoryReservationRepository;
import com.example.inventory_service.repository.TicketInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryReservationService {
    private final TicketInventoryRepository ticketInventoryRepository;
    private final InventoryReservationRepository reservationRepository;
    private final InventoryReservationProducer producer;

    @Transactional
    public InventoryReservationResponse create(ReservationRequestedMessage request){
        TicketInventory inventory = ticketInventoryRepository.findById(request.ticketInventoryId())
                .orElse(null);

        if (inventory == null
                || inventory.getPublishedEvent().isCancelled()
                || !inventory.canReserve(request.quantity())) {
            return publish(InventoryReservationResponse.rejected(request));
        }

        Instant now = Instant.now();

        InventoryReservation reservation = new InventoryReservation(
                request.reservationId(),
                inventory,
                request.quantity(),
                now.plus(Duration.ofMinutes(15)),
                now
        );
        reservationRepository.save(reservation);

        return publish(new InventoryReservationResponse(reservation));
    }

    @Transactional
    public void cancel(UUID reservationId){
        reservationRepository.findByReservationIdAndStatus(reservationId, ReservationStatus.RESERVED)
                .ifPresent(reservation -> {
                    reservation.release();
                    publish(new InventoryReservationResponse(reservation));
                });
    }

    @Transactional
    public void expireReservations(){
        Instant now = Instant.now();

        reservationRepository
                .findByStatusAndExpiresAtBefore(ReservationStatus.RESERVED, now)
                .forEach(reservation -> {
                    reservation.expire(now);
                    publish(new InventoryReservationResponse(reservation));
                });
    }

    @Transactional
    public void change(ReservationRequestedMessage request) {
        InventoryReservation reservation = reservationRepository
                .findByReservationIdAndStatus(request.reservationId(), ReservationStatus.RESERVED)
                .orElse(null);

        TicketInventory newInventory = ticketInventoryRepository
                .findById(request.ticketInventoryId())
                .orElse(null);

        if (newInventory == null || reservation == null) return;

        if(reservation.isExpired(Instant.now()) || !reservation.canChangeTo(newInventory, request.quantity())){
            publish(InventoryReservationResponse.changeRejected(request));
            return;
        }

        reservation.changeTo(newInventory, request.quantity());
        publish(InventoryReservationResponse.changed(reservation));
    }

    private InventoryReservationResponse publish(InventoryReservationResponse response) {
        producer.publish(response);
        return response;
    }
}
