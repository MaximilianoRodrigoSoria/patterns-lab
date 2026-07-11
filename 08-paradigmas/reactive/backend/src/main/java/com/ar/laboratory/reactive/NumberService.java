package com.ar.laboratory.reactive;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Lógica reactiva pura, sin capa web: describe pipelines de {@link Flux}/{@link Mono} que no se
 * ejecutan hasta que alguien se suscribe (naturaleza <i>lazy</i> de los publishers).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class NumberService {

    /**
     * Stream de {@code count} números emitidos uno a uno con una cadencia temporal. Cada elemento
     * se transforma (map) y se filtra: se demuestra un flujo asíncrono que emite en el tiempo.
     * El {@code delay} genera backpressure natural: el suscriptor recibe a medida que hay demanda.
     */
    public Flux<NumberEvent> numbers(int count, Duration tick) {
        return Flux.range(1, count)
                .delayElements(tick)                 // asíncrono: emite en el tiempo
                .map(n -> n * n)                     // operador: transformación
                .filter(n -> n % 2 == 1)             // operador: descarta pares
                .map(sq -> new NumberEvent(sq, Thread.currentThread().getName()));
    }

    /**
     * Composición de varios {@link Mono} sin bloquear: se combinan dos fuentes "asíncronas"
     * (simuladas con delay) mediante {@code zip}, y se compone el resultado con flatMap/map.
     */
    public Mono<ComputeResult> compute(int a, int b) {
        Mono<Integer> left = Mono.just(a).delayElement(Duration.ofMillis(40)).map(x -> x * 10);
        Mono<Integer> right = Mono.just(b).delayElement(Duration.ofMillis(40)).map(x -> x + 5);
        return Mono.zip(left, right)                 // espera ambas sin bloquear un hilo
                .flatMap(t -> Mono.just(t.getT1() + t.getT2()))
                .map(sum -> new ComputeResult(a, b, sum, Thread.currentThread().getName()));
    }

    /** Elemento de salida del stream reactivo. */
    public record NumberEvent(int value, String thread) {}

    /** Resultado de la composición no bloqueante de dos Mono. */
    public record ComputeResult(int a, int b, int result, String thread) {}
}
