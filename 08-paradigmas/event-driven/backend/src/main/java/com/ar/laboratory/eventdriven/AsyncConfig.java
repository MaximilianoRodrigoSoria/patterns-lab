package com.ar.laboratory.eventdriven;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Habilita {@code @Async} para que los listeners marcados corran en un pool aparte (reacción
 * asincrónica), sin frenar al productor del evento.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
@EnableAsync
public class AsyncConfig {
}
