package com.ar.laboratory.opentelemetry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo conceptual de <b>OpenTelemetry</b>: el modelo de <i>spans</i>, <i>traces</i> y
 * <i>context</i>. Una operación de negocio se divide en unidades de trabajo (spans); cada span
 * tiene un {@code traceId} común, un {@code spanId} propio y un {@code parentSpanId} que arma el
 * árbol de la traza.
 *
 * <p>Para ser auto-contenida (sin collector OTLP ni Jaeger), la traza se registra con un
 * {@code InMemoryTracer} escrito a mano. El foco está en el concepto: cómo se relacionan los
 * spans y cómo se propaga el contexto entre operaciones padre e hija.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class OpenTelemetryApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpenTelemetryApplication.class, args);
    }
}
