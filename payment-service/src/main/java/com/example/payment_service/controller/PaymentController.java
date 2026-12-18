package com.example.payment_service.controller;

import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.dto.PaymentWebhookRequest;
import com.example.payment_service.security.WebhookSignatureVerifier;
import com.example.payment_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService service;
    private final WebhookSignatureVerifier signatureVerifier;
    private final JsonMapper jsonMapper;

    @GetMapping("/reservation/{reservationId}")
    public ResponseEntity<PaymentResponse> findByReservationId(@PathVariable UUID reservationId) {
        return ResponseEntity.ok(service.findByReservationId(reservationId));
    }

    @PostMapping("/webhook")
    public ResponseEntity<PaymentResponse> webhook(
            @RequestHeader(name = "X-Signature", required = false) String signature,
            @RequestBody String body
    ) {
        if (!signatureVerifier.isValid(body, signature)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }
        return ResponseEntity.ok(service.processWebhook(readWebhook(body)));
    }

    private PaymentWebhookRequest readWebhook(String body) {
        try {
            return jsonMapper.readValue(body, PaymentWebhookRequest.class);
        } catch (JacksonException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid webhook body");
        }
    }
}
