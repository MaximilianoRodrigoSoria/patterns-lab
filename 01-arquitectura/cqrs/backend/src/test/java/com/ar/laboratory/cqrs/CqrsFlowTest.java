package com.ar.laboratory.cqrs;

import com.ar.laboratory.cqrs.read.ProductQueryService;
import com.ar.laboratory.cqrs.read.ProductView;
import com.ar.laboratory.cqrs.write.Commands;
import com.ar.laboratory.cqrs.write.ProductCommandService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el flujo CQRS: un comando (escritura) publica un evento que la proyección
 * traduce a una vista (lectura). El lado consulta ve el resultado, denormalizado.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest
class CqrsFlowTest {

    @Autowired
    private ProductCommandService commands;

    @Autowired
    private ProductQueryService queries;

    @Test
    void elComandoProyectaUnaVistaConsultable() {
        String id = commands.handle(new Commands.CreateProduct("Teclado", 1599900, 10));

        Optional<ProductView> view = queries.byId(id);
        assertThat(view).isPresent();
        assertThat(view.get().name()).isEqualTo("Teclado");
        assertThat(view.get().priceLabel()).isEqualTo("$15,999.00");
        assertThat(view.get().availability()).isEqualTo("EN STOCK");
    }

    @Test
    void elAjusteDeStockSeRefleyaEnLaVista() {
        String id = commands.handle(new Commands.CreateProduct("Mouse", 999900, 2));

        commands.handle(new Commands.AdjustStock(id, -2));

        ProductView view = queries.byId(id).orElseThrow();
        assertThat(view.stock()).isZero();
        assertThat(view.availability()).isEqualTo("SIN STOCK");
    }

    @Test
    void elCambioDePrecioSeRefleyaEnLaVista() {
        String id = commands.handle(new Commands.CreateProduct("Monitor", 5000000, 5));

        commands.handle(new Commands.ChangePrice(id, 4500000));

        ProductView view = queries.byId(id).orElseThrow();
        assertThat(view.priceCents()).isEqualTo(4500000);
        assertThat(view.priceLabel()).isEqualTo("$45,000.00");
    }
}
