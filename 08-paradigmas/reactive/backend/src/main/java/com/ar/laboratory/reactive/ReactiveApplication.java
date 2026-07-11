package com.ar.laboratory.reactive;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma <b>reactivo</b>: streams asíncronos y no bloqueantes con Spring WebFlux y
 * Project Reactor ({@link reactor.core.publisher.Mono} / {@link reactor.core.publisher.Flux}).
 *
 * <p>A diferencia del modelo imperativo bloqueante (un hilo por request esperando I/O), el modelo
 * reactivo describe <i>qué</i> transformación aplicar a los datos cuando lleguen y deja que un
 * pequeño event loop procese miles de flujos sin bloquear hilos. El consumidor pide datos a su
 * ritmo (<i>backpressure</i>) y los operadores (map, flatMap, filter, zip) componen el pipeline.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class ReactiveApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReactiveApplication.class, args);
    }
}
