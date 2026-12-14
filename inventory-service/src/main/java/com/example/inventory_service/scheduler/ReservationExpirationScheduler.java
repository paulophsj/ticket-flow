package com.example.inventory_service.scheduler;

import com.example.inventory_service.service.InventoryReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationExpirationScheduler {

    private final InventoryReservationService service;

    @Scheduled(fixedDelay = 60_000)
    public void expireReservations() {
        service.expireReservations();
    }
}