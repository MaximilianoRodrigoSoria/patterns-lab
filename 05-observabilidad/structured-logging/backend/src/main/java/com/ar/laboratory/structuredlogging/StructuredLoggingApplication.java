package com.ar.laboratory.structuredlogging;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo conceptual de <b>Structured Logging</b>: en vez de líneas de texto libre, cada evento se
 * emite como un objeto <b>JSON</b> con campos fijos (timestamp, level, message) y campos de
 * contexto tomados del <b>MDC</b> (traceId, userId). Así los logs son buscables y filtrables por
 * campo en un backend como ELK, Loki o Datadog.
 *
 * <p>El encoder JSON vive en {@code logback-spring.xml} (pattern manual, sin dependencias de
 * red). El {@code MDC} se completa por request y se limpia al terminar.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class StructuredLoggingApplication {

    public static void main(String[] args) {
        SpringApplication.run(StructuredLoggingApplication.class, args);
    }
}
