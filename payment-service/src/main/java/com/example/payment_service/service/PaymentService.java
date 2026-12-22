package com.example.payment_service.service;

import com.example.payment_service.dto.InventoryReservationMessage;
import com.example.payment_service.dto.PaymentResponse;
import com.example.payment_service.dto.PaymentWebhookRequest;
import com.example.payment_service.enums.PaymentStatus;
import com.example.payment_service.model.Payment;
import com.example.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository repository;
    private final ApplicationEventPublisher events;

    @Transactional
    public void create(InventoryReservationMessage message){
        if (repository.existsByReservationId(message.reservationId())) return;
        Payment payment = new Payment(message.reservationId(), message.amount());
        repository.save(payment);
    }

    @Transactional
    public void changeAmount(InventoryReservationMessage message){
        Payment payment = findPayment(message.reservationId());
        payment.changeAmount(message.amount());
    }

    @Transactional
    public void release(InventoryReservationMessage message) {
        Payment payment = findPayment(message.reservationId());

        switch (payment.getStatus()) {
            case PENDING -> payment.cancel();
            case APPROVED -> {
                payment.refund();
                events.publishEvent(new PaymentResponse(payment));
            }
            default -> { }
        }
    }

    @Transactional(readOnly = true)
    public PaymentResponse findByReservationId(UUID reservationId) {
        return new PaymentResponse(findPayment(reservationId));
    }

    @Transactional
    public PaymentResponse processWebhook(PaymentWebhookRequest request) {
        if (request.paymentId() == null || request.status() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "paymentId and status are required");
        }

        Payment payment = repository.findById(request.paymentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));

        try {
            switch (request.status()) {
                case APPROVED -> payment.approve();
                case DECLINED -> payment.decline();
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Webhook status must be APPROVED or DECLINED");
            }
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }

        PaymentResponse response = new PaymentResponse(payment);
        events.publishEvent(response);
        return response;
    }

    private Payment findPayment(UUID reservationId){
        return repository.findByReservationId(reservationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found for reservation " + reservationId));
    }
}
