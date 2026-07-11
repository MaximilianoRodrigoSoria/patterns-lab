package com.ar.laboratory.outbox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Demo del patrón Transactional Outbox.
 *
 * <p>Resuelve el <b>dual-write</b>: el cambio de negocio y el evento a publicar se guardan
 * en la MISMA transacción (tabla outbox). Un relay programado publica luego los eventos al
 * broker y los marca como publicados, garantizando entrega at-least-once sin 2PC.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@EnableScheduling
public class OutboxApplication {

    public static void main(String[] args) {
        SpringApplication.run(OutboxApplication.class, args);
    }
}
