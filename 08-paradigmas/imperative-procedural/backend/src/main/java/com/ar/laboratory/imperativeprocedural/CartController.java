package com.ar.laboratory.imperativeprocedural;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Expone el cálculo imperativo del total del carrito.
 *
 * <pre>
 *   GET /total?vip=true    → desglose calculado paso a paso (CartProcedures.total)
 *   GET /trace?vip=true    → la traza de mutación de estado (para enseñar el estilo)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class CartController {

    @GetMapping("/total")
    public CartProcedures.Breakdown total(@RequestParam(defaultValue = "false") boolean vip) {
        return CartProcedures.total(vip);
    }

    @GetMapping("/trace")
    public List<String> trace(@RequestParam(defaultValue = "false") boolean vip) {
        return CartProcedures.trace(vip);
    }
}
