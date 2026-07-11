package com.ar.laboratory.debezium;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Demo de Debezium: la herramienta de CDC más usada. Lee el log de la base y produce eventos
 * con un <b>envelope</b> estándar {@code {op, before, after, source}} hacia un topic (Kafka).
 * La demo simula la base, el log y el conector, para mostrar el formato y el flujo.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@EnableScheduling
public class DebeziumApplication {

    public static void main(String[] args) {
        SpringApplication.run(DebeziumApplication.class, args);
    }
}
