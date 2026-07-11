package com.ar.laboratory.strangler.api;

import com.ar.laboratory.strangler.ops.ProductOps;
import com.ar.laboratory.strangler.routing.MigrationRouter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Fachada (strangler facade): el cliente siempre le habla a ella. Por cada operación, la
 * fachada consulta al {@link MigrationRouter} y delega en el sistema legacy o en el nuevo.
 * El campo "servedBy" en la respuesta muestra cuál atendió.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class StranglerController {

    private final Map<String, ProductOps> systems; // "legacy" / "modern" (por nombre de bean)
    private final MigrationRouter router;

    public StranglerController(Map<String, ProductOps> systems, MigrationRouter router) {
        this.systems = systems;
        this.router = router;
    }

    @GetMapping("/shop/price/{sku}")
    public Map<String, Object> price(@PathVariable String sku) {
        return system("price").price(sku);
    }

    @GetMapping("/shop/catalog")
    public List<Map<String, Object>> catalog() {
        return system("catalog").catalog();
    }

    private ProductOps system(String operation) {
        return systems.get(router.target(operation));
    }
}
