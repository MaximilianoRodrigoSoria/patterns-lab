package com.ar.laboratory.concurrent;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints que demuestran la ejecución concurrente y el contraste de tiempos.
 *
 * <pre>
 *   GET /parallel?tasks=5           tiempos: secuencial vs virtual threads vs pool fijo
 *   GET /race?threads=8&iters=100000  demo de race condition (contador inseguro vs atómico)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class ConcurrentController {

    private final TaskService service;

    public ConcurrentController(TaskService service) {
        this.service = service;
    }

    @GetMapping("/parallel")
    public TaskService.Timings parallel(@RequestParam(defaultValue = "5") int tasks) {
        int bounded = Math.max(1, Math.min(tasks, 200));
        return service.measure(bounded);
    }

    @GetMapping("/race")
    public TaskService.RaceResult race(@RequestParam(defaultValue = "8") int threads,
                                       @RequestParam(defaultValue = "100000") int iters) {
        int t = Math.max(1, Math.min(threads, 64));
        int i = Math.max(1, Math.min(iters, 1_000_000));
        return service.raceDemo(t, i);
    }
}
