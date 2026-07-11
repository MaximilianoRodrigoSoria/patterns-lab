package com.ar.laboratory.circuitbreaker;

import org.springframework.stereotype.Component;

/**
 * Cliente a una dependencia inestable (simulada). Con {@code fail=true} lanza excepción en
 * cada llamada, para forzar la apertura del circuito y demostrar el patrón.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class FlakyClient {

    private volatile boolean fail = false;

    public String charge(String orderId) {
        if (fail) {
            throw new IllegalStateException("dependencia caida (simulada)");
        }
        return "cobro OK para " + orderId;
    }

    public void setFail(boolean fail) {
        this.fail = fail;
    }

    public boolean isFail() {
        return fail;
    }
}
