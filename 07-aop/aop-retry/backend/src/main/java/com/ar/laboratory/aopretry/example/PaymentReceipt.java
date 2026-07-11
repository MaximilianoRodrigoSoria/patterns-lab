package com.ar.laboratory.aopretry.example;

/**
 * Comprobante devuelto cuando el pago finalmente prospera.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public record PaymentReceipt(String paymentId, int attemptThatSucceeded, String status) {
}
