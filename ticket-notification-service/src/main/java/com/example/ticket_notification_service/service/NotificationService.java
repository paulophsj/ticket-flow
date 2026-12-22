package com.example.ticket_notification_service.service;

import com.example.ticket_notification_service.dto.ReservationStatusChangedMessage;
import com.example.ticket_notification_service.model.Notification;
import com.example.ticket_notification_service.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repository;
    private final JavaMailSender mailSender;

    @Value("${notification.from}")
    private String from;

    @Transactional
    public void notify(ReservationStatusChangedMessage message) {
        if (repository.existsByReservationIdAndStatus(message.reservationId(), message.status())) return;

        repository.saveAndFlush(new Notification(message.reservationId(), message.customerEmail(), message.status()));

        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom(from);
        email.setTo(message.customerEmail());
        email.setSubject(subject(message));
        email.setText(text(message) + "\n\nReserva: " + message.reservationId());
        mailSender.send(email);
    }

    private String subject(ReservationStatusChangedMessage message) {
        return switch (message.status()) {
            case RESERVED -> "Reserva recebida";
            case REJECTED -> "Reserva não realizada";
            case CONFIRMED -> "Ingressos confirmados";
            case CANCELLED -> "Reserva cancelada";
            case EXPIRED -> "Reserva expirada";
            default -> throw new IllegalArgumentException("No notification for status " + message.status());
        };
    }

    private String text(ReservationStatusChangedMessage message) {
        int quantity = message.quantity();
        return switch (message.status()) {
            case RESERVED -> "Sua reserva de " + quantity + " ingresso(s) foi feita. Conclua o pagamento em até 15 minutos.";
            case REJECTED -> "Não havia ingressos suficientes para a sua reserva de " + quantity + " ingresso(s).";
            case CONFIRMED -> "Pagamento aprovado! Seus " + quantity + " ingresso(s) estão confirmados.";
            case CANCELLED -> "Sua reserva de " + quantity + " ingresso(s) foi cancelada. Se você já tinha pago, o valor será estornado.";
            case EXPIRED -> "O prazo de pagamento terminou e sua reserva de " + quantity + " ingresso(s) expirou.";
            default -> throw new IllegalArgumentException("No notification for status " + message.status());
        };
    }
}
