package com.example.reservation_service.services;

import com.example.reservation_service.dto.ReservationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.UUID;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
public class IdempotencyService {
    private static final String PROCESSING = "processing";
    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate redis;
    private final ReservationService reservationService;

    public ReservationResponse execute(String key, Supplier<ReservationResponse> action) {
        Boolean first = redis.opsForValue().setIfAbsent(key, PROCESSING, TTL);
        if (!Boolean.TRUE.equals(first)) {
            return findPrevious(key);
        }

        try {
            ReservationResponse response = action.get();
            redis.opsForValue().set(key, response.id().toString(), TTL);
            return response;
        } catch (RuntimeException exception) {
            redis.delete(key);
            throw exception;
        }
    }

    private ReservationResponse findPrevious(String key) {
        String reservationId = redis.opsForValue().get(key);
        if (reservationId == null || PROCESSING.equals(reservationId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Request with this Idempotency-Key is already in progress");
        }
        return reservationService.findById(UUID.fromString(reservationId));
    }
}