package com.ar.laboratory.aopmetrics.example;

import com.ar.laboratory.aopmetrics.shared.MetricsRegistry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API REST de demostracion del aspecto de metricas.
 *
 * <ul>
 *   <li>GET /api/v1/fibonacci/{n} -> calcula fib(n) (metodo @Timed).</li>
 *   <li>GET /api/v1/prime/{n}     -> chequea si n es primo (metodo @Timed).</li>
 *   <li>GET /metrics-aop          -> conteo + duracion (total/promedio/max) por metodo.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class MathController {

    private final MathService mathService;
    private final MetricsRegistry registry;

    public MathController(MathService mathService, MetricsRegistry registry) {
        this.mathService = mathService;
        this.registry = registry;
    }

    @GetMapping("/api/v1/fibonacci/{n}")
    public Map<String, Object> fibonacci(@PathVariable int n) {
        return Map.of("n", n, "result", mathService.fibonacci(n));
    }

    @GetMapping("/api/v1/prime/{n}")
    public Map<String, Object> prime(@PathVariable long n) {
        return Map.of("n", n, "prime", mathService.isPrime(n));
    }

    @GetMapping("/metrics-aop")
    public Map<String, Object> metrics() {
        return registry.snapshot();
    }
}
