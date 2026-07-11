package com.ar.laboratory.healthchecks;

import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el HealthIndicator custom: UP cuando el warehouse es alcanzable, DOWN cuando se
 * degrada la dependencia.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class InventoryHealthIndicatorTest {

    private final InventoryHealthIndicator indicator = new InventoryHealthIndicator();

    @Test
    void reportaUpCuandoElWarehouseEsAlcanzable() {
        Health health = indicator.health();
        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("warehouse", "reachable");
    }

    @Test
    void reportaDownCuandoSeDegradaLaDependencia() {
        indicator.setWarehouseReachable(false);
        Health health = indicator.health();
        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsEntry("warehouse", "unreachable");
    }
}
