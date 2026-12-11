package com.example.reservation_service.services;

import com.example.reservation_service.dto.CreateReservationRequest;
import com.example.reservation_service.dto.ReservationRequestedMessage;
import com.example.reservation_service.dto.ReservationResponse;
import com.example.reservation_service.model.Reservation;
import com.example.reservation_service.producer.ReservationProducer;
import com.example.reservation_service.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
