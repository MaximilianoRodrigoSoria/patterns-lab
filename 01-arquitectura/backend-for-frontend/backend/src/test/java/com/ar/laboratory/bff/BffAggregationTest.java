package com.ar.laboratory.bff;

import com.ar.laboratory.bff.mobile.MobileHomeController.MobileHome;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que el BFF agrega los tres servicios en una única respuesta a medida de la home.
 * Corre en un puerto fijo para que el BFF se llame a sí mismo (servicios internos simulados).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT,
        properties = {"server.port=18080", "bff.self-base-url=http://localhost:18080"})
class BffAggregationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void agregaTresServiciosEnUnaRespuestaAMedida() {
        MobileHome home = rest.getForObject("http://localhost:18080/bff/mobile/home?userId=5", MobileHome.class);

        assertThat(home).isNotNull();
        assertThat(home.greeting()).contains("Maxi");
        assertThat(home.ordersCount()).isEqualTo(2);
        assertThat(home.topPicks()).hasSize(3);
    }
}
