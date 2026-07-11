package com.ar.laboratory.strangler.routing;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarda, por operación, si el tráfico va al sistema "legacy" o al "modern". Empieza con una
 * migración parcial (price ya migrado, catalog todavía en legacy) y permite mover cada
 * operación en caliente, mostrando el avance incremental del estrangulamiento.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class MigrationRouter {

    private final Map<String, String> targets = new ConcurrentHashMap<>();

    public MigrationRouter() {
        targets.put("price", "modern");   // ya migrado al sistema nuevo
        targets.put("catalog", "legacy"); // todavía en el legacy
    }

    /** Nombre del bean (legacy | modern) que debe atender esta operación. */
    public String target(String operation) {
        return targets.getOrDefault(operation, "legacy");
    }

    public void migrate(String operation, String target) {
        if (!target.equals("legacy") && !target.equals("modern")) {
            throw new IllegalArgumentException("target debe ser 'legacy' o 'modern'");
        }
        targets.put(operation, target);
    }

    public Map<String, String> state() {
        return new LinkedHashMap<>(targets);
    }
}
