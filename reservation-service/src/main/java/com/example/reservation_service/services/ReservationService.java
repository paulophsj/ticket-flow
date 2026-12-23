package com.example.reservation_service.services;

import com.example.reservation_service.dto.ChangeReservationRequest;
import com.example.reservation_service.dto.CreateReservationRequest;
import com.example.reservation_service.dto.ReservationRequestedMessage;
import com.example.reservation_service.dto.ReservationResponse;
import com.example.reservation_service.dto.ReservationStatusChangedMessage;
import com.example.reservation_service.enums.ReservationStatus;
import com.example.reservation_service.model.Reservation;
import com.example.reservation_service.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private static final Duration PENDING_TIMEOUT = Duration.ofMinutes(5);

    private final ApplicationEventPublisher events;
    private final ReservationRepository repository;

    @Transactional
    public ReservationResponse create(
            CreateReservationRequest request
    ){
        Reservation reservation = new Reservation(
                request.ticketInventoryId(),
                request.customerEmail(),
                request.quantity()
        );
        repository.save(reservation);

        events.publishEvent(new ReservationRequestedMessage(reservation));
        return new ReservationResponse(reservation);
    }

    @Transactional(readOnly = true)
    public ReservationResponse findById(UUID reservationId) {
        return new ReservationResponse(findReservation(reservationId));
    }

    @Transactional
    public void reserve(UUID reservationId, Instant expiresAt) {
        Reservation reservation = findReservation(reservationId);
        reservation.reserve(expiresAt);
        publishStatus(reservation);
    }

    @Transactional
    public void reject(UUID reservationId) {
        Reservation reservation = findReservation(reservationId);
        reservation.reject();
        publishStatus(reservation);
    }

    @Transactional
    public void confirm(UUID reservationId) {
        Reservation reservation = findReservation(reservationId);
        reservation.confirm();
        publishStatus(reservation);
    }

    @Transactional
    public ReservationResponse cancel(UUID reservationId) {
        Reservation reservation = findReservation(reservationId);
        try {
            reservation.cancel();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
        events.publishEvent(new ReservationRequestedMessage(reservation));
        publishStatus(reservation);
        return new ReservationResponse(reservation);
    }

    @Transactional
    public void release(UUID reservationId) {
        Reservation reservation = findReservation(reservationId);
        if (reservation.getStatus() != ReservationStatus.CANCELLED) {
            reservation.release();
            publishStatus(reservation);
        }
    }

    @Transactional
    public void expired(UUID reservationId) {
        Reservation reservation = findReservation(reservationId);
        if (reservation.getStatus() == ReservationStatus.RESERVED
                || reservation.getStatus() == ReservationStatus.CHANGE_REQUESTED) {
            reservation.expire();
            publishStatus(reservation);
        }
    }

    @Transactional
    public void expirePendingReservations() {
        Instant limit = Instant.now().minus(PENDING_TIMEOUT);

        repository.findByStatusAndCreatedAtBefore(ReservationStatus.PENDING, limit)
                .forEach(reservation -> {
                    reservation.expirePending();
                    publishStatus(reservation);
                });
    }

    @Transactional
    public ReservationResponse requestChange(UUID reservationId, ChangeReservationRequest request){
        Reservation reservation = findReservation(reservationId);
        try {
            reservation.change(request);
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
        events.publishEvent(new ReservationRequestedMessage(reservation));
        return new ReservationResponse(reservation);
    }

    @Transactional
    public void changeAccepted(UUID reservationId){
        findReservation(reservationId).changeAccepted();
    }

    @Transactional
    public void changeRejected(UUID reservationId, Integer quantity){
        findReservation(reservationId).changeRejected(quantity);
    }

    private void publishStatus(Reservation reservation) {
        events.publishEvent(new ReservationStatusChangedMessage(reservation));
    }

    private Reservation findReservation(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }
}
