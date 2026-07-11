package com.ar.laboratory.kafka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Demo de los conceptos de Kafka con un broker en memoria (auto-contenido, sin dependencias
 * externas), para enseñar: topic como <b>log append-only</b>, offset, key y consumo por
 * polling que avanza su offset.
 *
 * <p>En producción sería Apache Kafka + spring-kafka; acá el foco está en los conceptos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@EnableScheduling
public class KafkaApplication {

    public static void main(String[] args) {
        SpringApplication.run(KafkaApplication.class, args);
    }
}
