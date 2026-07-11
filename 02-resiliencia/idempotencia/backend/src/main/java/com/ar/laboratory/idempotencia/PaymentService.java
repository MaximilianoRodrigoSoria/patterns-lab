package com.ar.laboratory.idempotencia;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Procesa pagos de forma idempotente. Guarda, por {@code Idempotency-Key}, el resultado de la
 * primera ejecución; si llega la misma clave otra vez, devuelve ese resultado marcado como
 * {@code replayed} — sin volver a cobrar.
 *
 * <p>Store en memoria para la demo; en producción sería una tabla/Redis con TTL y unicidad
 * sobre la clave.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class PaymentService {

    public record PaymentResult(String paymentId, long amountCents, boolean replayed) {
    }

    private final Map<String, String> keyToPaymentId = new ConcurrentHashMap<>();

    public PaymentResult pay(String idempotencyKey, long amountCents) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("falta el header Idempotency-Key");
        }
        // computeIfAbsent hace atómico el "chequear y crear" para la misma clave.
        boolean[] created = {false};
        String paymentId = keyToPaymentId.computeIfAbsent(idempotencyKey, k -> {
            created[0] = true;
            return "PAY-" + UUID.randomUUID().toString().substring(0, 8); // "cobra" una sola vez
        });
        return new PaymentResult(paymentId, amountCents, !created[0]);
    }

    public Map<String, String> store() {
        return Map.copyOf(keyToPaymentId);
    }
}
