package com.ar.laboratory.strangler;

import com.ar.laboratory.strangler.api.StranglerController;
import com.ar.laboratory.strangler.ops.LegacyProductOps;
import com.ar.laboratory.strangler.ops.ModernProductOps;
import com.ar.laboratory.strangler.ops.ProductOps;
import com.ar.laboratory.strangler.routing.MigrationRouter;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el enrutamiento incremental: cada operación va al sistema que indica el router, y
 * migrar una operación en caliente cambia quién la atiende — sin tocar el cliente.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class StranglerRoutingTest {

    private final Map<String, ProductOps> systems = Map.of(
            "legacy", new LegacyProductOps(), "modern", new ModernProductOps());
    private final MigrationRouter router = new MigrationRouter();
    private final StranglerController facade = new StranglerController(systems, router);

    @Test
    void estadoInicial_priceEnModern_catalogEnLegacy() {
        assertThat(facade.price("KB-01").get("servedBy")).isEqualTo("modern");
        assertThat(facade.catalog().get(0).get("servedBy")).isEqualTo("legacy");
    }

    @Test
    void migrarCatalogEnCalienteMueveElTraficoAlSistemaNuevo() {
        router.migrate("catalog", "modern");
        assertThat(facade.catalog().get(0).get("servedBy")).isEqualTo("modern");
        // price sigue en modern; nada del cliente cambió
        assertThat(facade.price("KB-01").get("servedBy")).isEqualTo("modern");
    }
}
