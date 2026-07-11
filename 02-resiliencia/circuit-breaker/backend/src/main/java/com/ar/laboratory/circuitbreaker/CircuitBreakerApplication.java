package com.ar.laboratory.circuitbreaker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Circuit Breaker con Resilience4j.
 *
 * <p>Un cortacircuitos envuelve las llamadas a una dependencia inestable. Si la tasa de fallos
 * supera un umbral, el circuito se ABRE y las llamadas siguientes fallan rápido (o van a un
 * fallback) sin castigar a la dependencia; tras un tiempo pasa a SEMIABIERTO para probar si se
 * recuperó, y si va bien vuelve a CERRADO.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class CircuitBreakerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CircuitBreakerApplication.class, args);
    }
}
