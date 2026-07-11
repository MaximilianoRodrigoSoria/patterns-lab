package com.ar.laboratory.logicrules;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Expone el motor de reglas: dados los hechos (vip, subtotal), el engine infiere el resultado.
 *
 * <pre>
 *   GET /evaluate?vip=true&amp;subtotal=1100  → hechos deducidos + reglas disparadas
 *   GET /rules                              → las reglas declaradas
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class CartController {

    private final RulesEngine engine = new RulesEngine(CartRules.rules());

    @GetMapping("/evaluate")
    public RulesEngine.Result evaluate(@RequestParam(defaultValue = "false") boolean vip,
                                       @RequestParam(defaultValue = "1100") double subtotal) {
        Map<String, Object> facts = new HashMap<>();
        facts.put("vip", vip);
        facts.put("subtotal", subtotal);
        return engine.run(facts);
    }

    @GetMapping("/rules")
    public List<Map<String, String>> rules() {
        return CartRules.rules().stream()
                .map(r -> Map.of("name", r.name(), "description", r.description()))
                .toList();
    }
}
