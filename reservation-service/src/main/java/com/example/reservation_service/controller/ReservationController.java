package com.example.reservation_service.controller;

import com.example.reservation_service.dto.ChangeReservationRequest;
import com.example.reservation_service.dto.CreateReservationRequest;
import com.example.reservation_service.dto.ReservationResponse;
import com.example.reservation_service.services.IdempotencyService;
import com.example.reservation_service.services.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Controller
@RequestMapping("/reservation")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService service;
    private final IdempotencyService idempotencyService;

    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            @RequestHeader("Idempotency-Key")
            String idempotencyKey,
            @RequestBody
            @Valid
            CreateReservationRequest request
    ){
        String key = "idempotency:reservation:" + request.customerEmail() + ":" + idempotencyKey;
        return new ResponseEntity<ReservationResponse>(idempotencyService.execute(key, () -> service.create(request)), HttpStatus.OK);
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> findById(@PathVariable UUID reservationId){
        return ResponseEntity.ok(service.findById(reservationId));
    }

    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable UUID reservationId){
        return ResponseEntity.ok(service.cancel(reservationId));
    }

    @PutMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> requestChange(@PathVariable UUID reservationId, @RequestBody @Valid ChangeReservationRequest request){
        return ResponseEntity.ok(service.requestChange(reservationId, request));
    }
}
