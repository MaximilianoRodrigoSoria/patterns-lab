package com.ar.laboratory.logicrules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Motor de inferencia por <b>encadenamiento hacia adelante</b> (forward chaining): sobre una memoria
 * de trabajo con los hechos iniciales, dispara las reglas cuya condición se cumple y que aportan
 * hechos nuevos, y repite hasta alcanzar un <b>punto fijo</b> (ninguna regla agrega información).
 * El orden de escritura de las reglas no dicta el algoritmo: el motor deduce.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class RulesEngine {

    private static final int MAX_PASSES = 100;   // guarda contra bucles

    private final List<Rule> rules;

    public RulesEngine(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public Result run(Map<String, Object> facts) {
        Map<String, Object> wm = new HashMap<>(facts);   // memoria de trabajo
        List<String> fired = new ArrayList<>();
        boolean changed = true;
        int passes = 0;

        while (changed && passes++ < MAX_PASSES) {
            changed = false;
            for (Rule rule : rules) {
                if (rule.when().test(wm)) {
                    Map<String, Object> before = new HashMap<>(wm);
                    rule.then().accept(wm);          // agrega hechos derivados
                    if (!before.equals(wm)) {        // sólo cuenta si dedujo algo nuevo
                        fired.add(rule.name());
                        changed = true;
                    }
                }
            }
        }
        return new Result(wm, fired);
    }

    /** Resultado de la inferencia: hechos finales y reglas que se dispararon (en orden). */
    public record Result(Map<String, Object> facts, List<String> firedRules) {
    }
}
