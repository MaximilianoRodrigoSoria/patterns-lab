package com.ar.laboratory.concurrent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma <b>concurrente / paralelo</b>: ejecutar N tareas a la vez y combinar sus
 * resultados con {@link java.util.concurrent.CompletableFuture}, un
 * {@link java.util.concurrent.ExecutorService} y <b>virtual threads</b> de Java 21.
 *
 * <p><b>Concurrencia</b> es estructurar el programa en tareas que progresan de forma independiente;
 * <b>paralelismo</b> es ejecutarlas realmente al mismo tiempo (varios núcleos). Para tareas con
 * mucha espera de I/O, los <b>hilos virtuales</b> permiten lanzar miles a un costo mínimo. El
 * contraste con la ejecución secuencial se ve en los tiempos que devuelve el endpoint.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class ConcurrentApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConcurrentApplication.class, args);
    }
}
