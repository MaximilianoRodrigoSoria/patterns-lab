package com.ar.laboratory.healthchecks;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * HealthIndicator custom. El nombre del bean ({@code inventoryHealthIndicator}) hace que Actuator
 * publique este check bajo la clave {@code inventory} en {@code /actuator/health} y en el grupo
 * de readiness. Reporta {@code DOWN} si la dependencia simulada (el warehouse) no es alcanzable.
 *
 * <p>El estado se puede alternar en runtime para ver cómo la readiness pasa a DOWN sin matar el
 * proceso (la liveness sigue UP).</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component("inventoryHealthIndicator")
public class InventoryHealthIndicator implements HealthIndicator {

    private final AtomicBoolean warehouseReachable = new AtomicBoolean(true);

    @Override
    public Health health() {
        if (!warehouseReachable.get()) {
            return Health.down()
                    .withDetail("warehouse", "unreachable")
                    .withDetail("hint", "sin acceso al depósito: no listo para tráfico")
                    .build();
        }
        return Health.up()
                .withDetail("warehouse", "reachable")
                .withDetail("stock", 42)
                .build();
    }

    /** Permite degradar/recuperar la dependencia en runtime (para la demo). */
    public void setWarehouseReachable(boolean reachable) {
        warehouseReachable.set(reachable);
    }

    public boolean isWarehouseReachable() {
        return warehouseReachable.get();
    }
}
