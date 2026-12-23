package com.example.reservation_service.scheduler;

import com.example.reservation_service.services.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PendingReservationExpirationScheduler {

    private final ReservationService service;

    @Scheduled(fixedDelay = 60_000)
    public void expirePendingReservations() {
        service.expirePendingReservations();
    }
}
