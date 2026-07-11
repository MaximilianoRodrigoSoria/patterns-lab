package com.ar.laboratory.opentelemetry;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Tracer en memoria (sin collector externo). Mantiene una <b>pila de contexto</b> por hilo: al
 * iniciar un span, el span activo en el tope de la pila se convierte en su padre y le presta el
 * {@code traceId}. Así el árbol de la traza se arma solo, igual que hace el SDK de OpenTelemetry
 * con el <i>current context</i>.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class InMemoryTracer {

    private static final SecureRandom RND = new SecureRandom();

    /** Contexto activo por hilo: la propagación in-process de OpenTelemetry. */
    private final ThreadLocal<Deque<Span>> context = ThreadLocal.withInitial(ArrayDeque::new);

    /** Todos los spans ya cerrados (memoria del tracer). */
    private final List<Span> finished = Collections.synchronizedList(new ArrayList<>());

    /**
     * Inicia un span. Si hay un span activo en el contexto, hereda su {@code traceId} y lo toma
     * como padre; si no, abre una traza nueva (span raíz).
     */
    public Span startSpan(String name) {
        Span parent = context.get().peek();
        String traceId = parent != null ? parent.getTraceId() : newId(32);
        String parentSpanId = parent != null ? parent.getSpanId() : null;
        Span span = new Span(traceId, newId(16), parentSpanId, name);
        context.get().push(span);
        return span;
    }

    /** Cierra el span, lo saca del contexto y lo guarda en la memoria del tracer. */
    public void endSpan(Span span) {
        span.end();
        Deque<Span> stack = context.get();
        if (!stack.isEmpty() && stack.peek() == span) {
            stack.pop();
        }
        finished.add(span);
    }

    /** Copia inmutable de todos los spans registrados. */
    public List<Span> finishedSpans() {
        synchronized (finished) {
            return List.copyOf(finished);
        }
    }

    private static String newId(int hexChars) {
        StringBuilder sb = new StringBuilder(hexChars);
        for (int i = 0; i < hexChars; i++) {
            sb.append(Integer.toHexString(RND.nextInt(16)));
        }
        return sb.toString();
    }
}
