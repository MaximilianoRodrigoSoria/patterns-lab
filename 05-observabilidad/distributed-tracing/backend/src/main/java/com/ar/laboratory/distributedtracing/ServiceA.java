package com.ar.laboratory.distributedtracing;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.List;

/**
 * Servicio "de entrada". Abre la traza (genera el {@code traceId} y su span raíz) y luego llama a
 * {@link ServiceB} <b>propagando el contexto</b>. Ensambla y devuelve ambos spans, que comparten
 * el mismo {@code traceId}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class ServiceA {

    private static final SecureRandom RND = new SecureRandom();
    private final ServiceB serviceB;

    public ServiceA(ServiceB serviceB) {
        this.serviceB = serviceB;
    }

    /** Ejecuta la operación distribuida y devuelve la traza ensamblada (spanA + spanB). */
    public List<Span> handleRequest() {
        String traceId = newId(32);
        String spanAId = newId(16);
        long start = System.currentTimeMillis();

        // ServiceA arma el contexto y lo "propaga" (en HTTP real: headers traceparent).
        TraceContext propagated = new TraceContext(traceId, spanAId);
        Span spanB = serviceB.handle(propagated);

        long durationA = System.currentTimeMillis() - start; // incluye la llamada a B
        Span spanA = new Span(traceId, spanAId, null, "service-a", "handle-request", durationA);

        return List.of(spanA, spanB);
    }

    private static String newId(int hexChars) {
        StringBuilder sb = new StringBuilder(hexChars);
        for (int i = 0; i < hexChars; i++) {
            sb.append(Integer.toHexString(RND.nextInt(16)));
        }
        return sb.toString();
    }
}
