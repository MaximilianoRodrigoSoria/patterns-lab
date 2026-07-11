package com.ar.laboratory.aopretry.example;

import com.ar.laboratory.aopretry.shared.Retryable;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simula una pasarela de pago inestable: falla las primeras {@code failTimes} llamadas de
 * cada {@code paymentId} y luego prospera. NO tiene bucle de retry: la anotacion
 * {@link Retryable} + el aspecto se encargan de reintentar.
 *
 * <p>El contador se resetea al lograr el exito, para que la demo sea repetible.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class PaymentService {

    private final ConcurrentHashMap<String, AtomicInteger> physicalCalls = new ConcurrentHashMap<>();

    @Retryable(maxAttempts = 3, backoffMillis = 200)
    public PaymentReceipt charge(String paymentId, int failTimes) {
        AtomicInteger calls = physicalCalls.computeIfAbsent(paymentId, k -> new AtomicInteger());
        int attempt = calls.incrementAndGet();

        if (attempt <= failTimes) {
            // Fallo transitorio: el aspecto lo captura y reintenta.
            throw new IllegalStateException(
                    "Fallo transitorio de la pasarela en el intento " + attempt + " para " + paymentId);
        }

        calls.set(0); // reset para que el siguiente request repita el patron
        return new PaymentReceipt(paymentId, attempt, "APPROVED");
    }
}
