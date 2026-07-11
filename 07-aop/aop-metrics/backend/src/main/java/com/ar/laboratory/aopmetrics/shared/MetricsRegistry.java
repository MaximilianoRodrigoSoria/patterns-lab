package com.ar.laboratory.aopmetrics.shared;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registro central de metricas por metodo (clave -> {@link MethodStat}).
 *
 * <p>Es un bean compartido: el aspecto escribe y el controller lee. Vive separado del
 * aspecto para que exponer las metricas no dependa de detalles internos del advice.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class MetricsRegistry {

    private final Map<String, MethodStat> stats = new ConcurrentHashMap<>();

    public void record(String metric, long millis) {
        stats.computeIfAbsent(metric, k -> new MethodStat()).record(millis);
    }

    /** Snapshot serializable de todas las metricas, listo para exponer en /metrics-aop. */
    public Map<String, Object> snapshot() {
        Map<String, Object> out = new LinkedHashMap<>();
        stats.forEach((metric, s) -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("count", s.getCount());
            row.put("totalMillis", s.getTotalMillis());
            row.put("avgMillis", Math.round(s.getAvgMillis() * 100.0) / 100.0);
            row.put("maxMillis", s.getMaxMillis());
            out.put(metric, row);
        });
        return out;
    }
}
