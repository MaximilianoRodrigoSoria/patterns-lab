package com.ar.laboratory.idempotencia;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * POST /pay con header Idempotency-Key. Repetir el mismo request (mismo key) devuelve el mismo
 * paymentId con {@code replayed:true}: no cobra dos veces.
 *
 * <pre>
 *   curl -X POST "localhost:8080/pay?amount=1500" -H "Idempotency-Key: abc-123"
 *   curl -X POST "localhost:8080/pay?amount=1500" -H "Idempotency-Key: abc-123"   # replayed
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/pay")
    public PaymentService.PaymentResult pay(@RequestHeader(value = "Idempotency-Key", required = false) String key,
                                            @RequestParam long amount) {
        return service.pay(key, amount);
    }
}
