package com.ar.laboratory.metaprogramming;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoints que exponen la metaprogramación por reflexión.
 *
 * <pre>
 *   GET /introspect?class=Product        schema descubierto por reflexión (@Describe)
 *   GET /invoke?method=priceWithTax      invoca un método por nombre sobre un Product de ejemplo
 * </pre>
 *
 * <p>El parámetro {@code class} se resuelve dentro de una <b>allow-list</b>: cargar clases
 * arbitrarias por nombre desde input externo es un riesgo de seguridad clásico de reflection.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class IntrospectController {

    private final Introspector introspector;

    // Allow-list: nunca cargar clases arbitrarias por nombre desde un request.
    private static final Map<String, Class<?>> ALLOWED = Map.of(
            "Product", Product.class,
            "Introspector", Introspector.class);

    public IntrospectController(Introspector introspector) {
        this.introspector = introspector;
    }

    @GetMapping("/introspect")
    public Object introspect(@RequestParam(defaultValue = "Product") String clazz) {
        Class<?> type = ALLOWED.get(clazz);
        if (type == null) {
            return Map.of("error", "clase no permitida", "allowed", ALLOWED.keySet());
        }
        return introspector.describe(type);
    }

    @GetMapping("/invoke")
    public Object invoke(@RequestParam(defaultValue = "priceWithTax") String method) {
        Product sample = new Product("SKU-1", "Teclado mecánico", 8990_00L, 12);
        try {
            Object result = introspector.invokeNoArg(sample, method);
            return Map.of("method", method, "result", result);
        } catch (ReflectiveOperationException e) {
            return Map.of("error", "no se pudo invocar '" + method + "'", "reason", String.valueOf(e.getMessage()));
        }
    }
}
