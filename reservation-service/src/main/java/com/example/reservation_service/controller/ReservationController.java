package com.example.reservation_service.controller;

import com.example.reservation_service.dto.CreateReservationRequest;
import com.example.reservation_service.dto.ReservationResponse;
import com.example.reservation_service.services.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reservation")
@RequiredArgsConstructor
public class ReservationController {
    private final ReservationService service;

    @PostMapping
    public ResponseEntity<ReservationResponse> create(
            @RequestBody
            @Valid
            CreateReservationRequest request
    ){
        return new ResponseEntity<ReservationResponse>(service.create(request), HttpStatus.OK);
    }
}
