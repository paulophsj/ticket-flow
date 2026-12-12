package com.example.reservation_service.services;

import com.example.reservation_service.dto.CreateReservationRequest;
import com.example.reservation_service.dto.CreateReservationReserveRequest;
import com.example.reservation_service.dto.ReservationRequestedMessage;
import com.example.reservation_service.dto.ReservationResponse;
import com.example.reservation_service.enums.ReservationStatus;
import com.example.reservation_service.model.Reservation;
import com.example.reservation_service.producer.ReservationProducer;
import com.example.reservation_service.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {
    private final ReservationProducer producer;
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

        producer.publish(new ReservationRequestedMessage(reservation));
        return new ReservationResponse(reservation);
    }
    /// Second Option: One Method, Several
    public record ReservationStatusChanged(
            UUID reservationId,
            ReservationStatus status,
            Instant expiresAt
    ){}

    @Transactional
    public void reservationStatusChange(ReservationStatusChanged reservationStatusChanged){
        if(
                reservationStatusChanged.status == ReservationStatus.RESERVED
                && reservationStatusChanged.expiresAt == null
        ){
            throw new IllegalArgumentException("Expired at is required");
        }

        Reservation reservation = findReservation(reservationStatusChanged.reservationId);

        switch (reservationStatusChanged.status()){
            case REJECTED -> reservation.reject();
            case CONFIRMED -> reservation.confirm();
            case CANCELLED -> reservation.cancel();
            case RESERVED -> reservation.reserve(reservationStatusChanged.expiresAt);
        }
    }

    /// First Option: Method per Method
    @Transactional
    public void reserve(CreateReservationReserveRequest request){
        Reservation reservation = findReservation(request.reservationId());
        reservation.reserve(request.expiresAt());
    }

    @Transactional
    public void reject(UUID reservationId){
        Reservation reservation = findReservation(reservationId);
        reservation.reject();
    }

    @Transactional
    public void confirm(UUID reservationId){
        Reservation reservation = findReservation(reservationId);
        reservation.confirm();
    }

    public Reservation findReservation(UUID id){
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }
}
