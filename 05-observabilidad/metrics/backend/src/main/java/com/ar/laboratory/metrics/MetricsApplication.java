package com.ar.laboratory.metrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo conceptual de <b>Metrics</b> con Micrometer + Actuator. Sobre un endpoint de negocio se
 * instrumentan los tres instrumentos básicos:
 * <ul>
 *   <li><b>Counter</b>: cuenta cuántas veces ocurre algo (checkouts realizados).</li>
 *   <li><b>Timer</b>: mide cuánto tarda una operación (latencia del checkout).</li>
 *   <li><b>Gauge</b>: refleja un valor instantáneo (checkouts en curso ahora mismo).</li>
 * </ul>
 * Todo se expone en formato Prometheus en {@code /actuator/prometheus} para que un scraper las
 * recolecte y un dashboard (Grafana) las grafique.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class MetricsApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetricsApplication.class, args);
    }
}
