package com.ar.laboratory.distributedtracing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo conceptual de <b>Distributed Tracing</b>: una traza que atraviesa dos "servicios". Aquí
 * {@code ServiceA} y {@code ServiceB} viven en el mismo proceso, pero A llama a B <b>propagando el
 * {@code traceId}</b> por un header simulado (como el {@code traceparent} de W3C Trace Context).
 * B crea su propio span con el <b>mismo</b> {@code traceId} y como padre el span de A: así ambos
 * spans quedan cosidos en una única traza distribuida.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class DistributedTracingApplication {

    public static void main(String[] args) {
        SpringApplication.run(DistributedTracingApplication.class, args);
    }
}
