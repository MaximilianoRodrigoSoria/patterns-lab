package com.ar.laboratory.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servicio de negocio instrumentado con los tres instrumentos de Micrometer. Los medidores se
 * registran una vez en el {@link MeterRegistry} y luego se actualizan en cada checkout; el
 * registro Prometheus los expone en {@code /actuator/prometheus}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class CheckoutService {

    private final Counter ordersCounter;      // total de checkouts
    private final Timer processingTimer;      // latencia de cada checkout
    private final AtomicInteger inFlight;     // checkouts en curso (gauge)

    public CheckoutService(MeterRegistry registry) {
        this.ordersCounter = Counter.builder("orders.placed.total")
                .description("Cantidad total de checkouts realizados")
                .register(registry);
        this.processingTimer = Timer.builder("orders.processing.time")
                .description("Tiempo de procesamiento de un checkout")
                .register(registry);
        // Gauge: Micrometer lee el AtomicInteger en cada scrape
        this.inFlight = registry.gauge("orders.inflight", new AtomicInteger(0));
    }

    /** Procesa un checkout actualizando counter, timer y gauge. */
    public Map<String, Object> checkout() {
        inFlight.incrementAndGet();
        try {
            return processingTimer.record(() -> {
                simulateWork();
                ordersCounter.increment();
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("status", "PLACED");
                out.put("ordersPlaced", (long) ordersCounter.count());
                out.put("inFlight", inFlight.get());
                return out;
            });
        } finally {
            inFlight.decrementAndGet();
        }
    }

    private static void simulateWork() {
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
