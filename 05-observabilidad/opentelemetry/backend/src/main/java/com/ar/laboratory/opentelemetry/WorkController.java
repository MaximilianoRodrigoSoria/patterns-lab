package com.ar.laboratory.opentelemetry;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Fachada REST que instrumenta una operación de negocio con el {@link InMemoryTracer}.
 *
 * <pre>
 *   GET /work     ejecuta una operación (span padre + span hijo) y devuelve la traza armada
 *   GET /traces   lista todos los spans registrados por el tracer
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class WorkController {

    private final InMemoryTracer tracer;

    public WorkController(InMemoryTracer tracer) {
        this.tracer = tracer;
    }

    @GetMapping("/work")
    public Map<String, Object> work() {
        Span parent = tracer.startSpan("handle-work");
        busy(15);

        Span child = tracer.startSpan("db-query");   // hereda traceId y toma a parent como padre
        busy(25);
        tracer.endSpan(child);

        tracer.endSpan(parent);

        Map<String, Object> trace = new LinkedHashMap<>();
        trace.put("traceId", parent.getTraceId());
        trace.put("spanCount", 2);
        trace.put("spans", List.of(parent, child));
        return trace;
    }

    @GetMapping("/traces")
    public List<Span> traces() {
        return tracer.finishedSpans();
    }

    private static void busy(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
