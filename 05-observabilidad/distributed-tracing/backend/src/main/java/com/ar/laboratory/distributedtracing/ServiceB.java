package com.ar.laboratory.distributedtracing;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

/**
 * Servicio "aguas abajo". Recibe el {@link TraceContext} propagado por ServiceA y crea su propio
 * span usando el <b>mismo traceId</b> y tomando como padre el span del llamador. Es la clave del
 * trazado distribuido: el receptor continúa la traza en lugar de empezar una nueva.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class ServiceB {

    private static final SecureRandom RND = new SecureRandom();

    public Span handle(TraceContext ctx) {
        long start = System.currentTimeMillis();
        busy(20); // trabajo simulado del servicio B
        long duration = System.currentTimeMillis() - start;
        return new Span(
                ctx.traceId(),          // MISMO traceId que ServiceA
                newSpanId(),
                ctx.parentSpanId(),     // padre = span de ServiceA
                "service-b",
                "load-inventory",
                duration);
    }

    private static String newSpanId() {
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            sb.append(Integer.toHexString(RND.nextInt(16)));
        }
        return sb.toString();
    }

    private static void busy(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
