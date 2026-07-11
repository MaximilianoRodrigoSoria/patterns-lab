package com.ar.laboratory.aopretry.example;

import com.ar.laboratory.aopretry.shared.RetryLog;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST de demostracion del aspecto de reintentos.
 *
 * <ul>
 *   <li>POST /api/v1/payments/{id}?failTimes=2 -> falla 2 veces y aprueba al 3er intento (dentro de maxAttempts=3).</li>
 *   <li>POST /api/v1/payments/{id}?failTimes=5 -> agota los 3 intentos y devuelve 500.</li>
 *   <li>GET  /api/v1/retry-log                 -> traza de todos los intentos observados.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class PaymentController {

    private final PaymentService paymentService;
    private final RetryLog retryLog;

    public PaymentController(PaymentService paymentService, RetryLog retryLog) {
        this.paymentService = paymentService;
        this.retryLog = retryLog;
    }

    @PostMapping("/api/v1/payments/{id}")
    public PaymentReceipt charge(@PathVariable String id,
                                 @RequestParam(defaultValue = "2") int failTimes) {
        return paymentService.charge(id, failTimes);
    }

    @GetMapping("/api/v1/retry-log")
    public List<RetryLog.Entry> log() {
        return retryLog.all();
    }
}
