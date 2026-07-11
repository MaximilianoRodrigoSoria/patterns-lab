package com.ar.laboratory.reactive;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Endpoints reactivos. Devuelven {@link Flux}/{@link Mono}: WebFlux se suscribe y escribe la
 * respuesta a medida que el pipeline emite, sin bloquear el hilo del event loop.
 *
 * <pre>
 *   GET /numbers?count=10             Flux&lt;NumberEvent&gt; (stream, uno a uno)
 *   GET /numbers?count=10 (SSE)       text/event-stream: se ven llegar en el tiempo
 *   GET /compute?a=3&amp;b=4          Mono compuesto (zip de dos fuentes async)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class ReactiveController {

    private final NumberService service;

    public ReactiveController(NumberService service) {
        this.service = service;
    }

    /** JSON: el cliente recibe el array cuando el Flux completa. */
    @GetMapping("/numbers")
    public Flux<NumberService.NumberEvent> numbers(@RequestParam(defaultValue = "10") int count) {
        return service.numbers(count, Duration.ofMillis(80));
    }

    /** Server-Sent Events: se aprecia el streaming, cada evento llega en el tiempo. */
    @GetMapping(value = "/numbers-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<NumberService.NumberEvent> numbersStream(@RequestParam(defaultValue = "10") int count) {
        return service.numbers(count, Duration.ofMillis(250));
    }

    /** Mono compuesto: combina dos fuentes asíncronas sin bloquear. */
    @GetMapping("/compute")
    public Mono<NumberService.ComputeResult> compute(@RequestParam(defaultValue = "3") int a,
                                                     @RequestParam(defaultValue = "4") int b) {
        return service.compute(a, b);
    }
}
