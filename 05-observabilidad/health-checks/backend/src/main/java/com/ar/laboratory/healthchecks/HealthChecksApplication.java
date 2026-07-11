package com.ar.laboratory.healthchecks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo conceptual de <b>Health Checks</b> con Actuator. Muestra tres piezas:
 * <ul>
 *   <li>Un <b>HealthIndicator custom</b> ({@code inventory}) que reporta UP/DOWN según una
 *       dependencia simulada (el "warehouse").</li>
 *   <li>La probe de <b>liveness</b> ({@code /actuator/health/liveness}): ¿el proceso está vivo?
 *       Si falla, el orquestador <b>reinicia</b> el pod.</li>
 *   <li>La probe de <b>readiness</b> ({@code /actuator/health/readiness}): ¿está listo para
 *       recibir tráfico? Si falla, el orquestador lo <b>saca del balanceo</b> (sin reiniciar).</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class HealthChecksApplication {

    public static void main(String[] args) {
        SpringApplication.run(HealthChecksApplication.class, args);
    }
}
