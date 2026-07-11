package com.ar.laboratory.objectoriented;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Expone el cálculo del total armado con objetos y polimorfismo.
 *
 * <pre>
 *   GET /total?vip=true      → desglose calculado por el objeto Cart
 *   GET /discounts?vip=true  → descuentos aplicados (labels polimórficos)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class CartController {

    @GetMapping("/total")
    public Cart.Breakdown total(@RequestParam(defaultValue = "false") boolean vip) {
        return Cart.sample(vip).breakdown();
    }

    @GetMapping("/discounts")
    public List<String> discounts(@RequestParam(defaultValue = "false") boolean vip) {
        return Cart.sample(vip).discounts().stream().map(Discount::label).toList();
    }
}
