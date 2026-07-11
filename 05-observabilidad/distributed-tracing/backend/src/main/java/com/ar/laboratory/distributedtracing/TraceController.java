package com.ar.laboratory.distributedtracing;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Endpoint que dispara la operación distribuida y devuelve la traza ensamblada mostrando ambos
 * spans (ServiceA y ServiceB) con el <b>mismo traceId</b>.
 *
 * <pre>
 *   GET /trace   ServiceA -> ServiceB (propaga traceId) -> traza con 2 spans
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class TraceController {

    private final ServiceA serviceA;

    public TraceController(ServiceA serviceA) {
        this.serviceA = serviceA;
    }

    @GetMapping("/trace")
    public Map<String, Object> trace() {
        List<Span> spans = serviceA.handleRequest();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("traceId", spans.get(0).traceId());
        out.put("services", List.of("service-a", "service-b"));
        out.put("spans", spans);
        return out;
    }
}
