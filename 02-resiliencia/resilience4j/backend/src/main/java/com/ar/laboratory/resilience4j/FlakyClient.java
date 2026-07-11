package com.ar.laboratory.resilience4j;

import org.springframework.stereotype.Component;

/**
 * Dependencia inestable controlable por un toggle, para ver actuar a los tres patrones juntos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class FlakyClient {

    private volatile boolean fail = false;

    public String greet() {
        if (fail) {
            throw new IllegalStateException("dependencia caida (simulada)");
        }
        return "hola desde el servicio";
    }

    public void setFail(boolean fail) {
        this.fail = fail;
    }

    public boolean isFail() {
        return fail;
    }
}
