package com.ar.laboratory.functional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Expone el cálculo funcional del total del carrito.
 *
 * <pre>
 *   GET /total?vip=true      → desglose vía funciones puras + streams
 *   GET /pipeline?vip=true   → la composición de funciones (andThen)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class CartController {

    @GetMapping("/total")
    public CartFunctions.Breakdown total(@RequestParam(defaultValue = "false") boolean vip) {
        return CartFunctions.total(vip);
    }

    @GetMapping("/pipeline")
    public List<String> pipeline(@RequestParam(defaultValue = "false") boolean vip) {
        return CartFunctions.pipeline(vip);
    }
}
