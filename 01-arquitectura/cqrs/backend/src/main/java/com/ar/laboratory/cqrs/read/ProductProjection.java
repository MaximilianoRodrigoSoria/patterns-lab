package com.ar.laboratory.cqrs.read;

import com.ar.laboratory.cqrs.events.DomainEvents;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Proyección (projector): escucha los eventos de dominio del lado de escritura y mantiene
 * actualizado el read model. Es el único componente que escribe en el read store.
 *
 * <p>Aquí la proyección es síncrona (mismo hilo). En un sistema real suele ser asíncrona
 * (vía Kafka/cola), lo que introduce <b>consistencia eventual</b>: el read model puede ir
 * unos milisegundos por detrás del write model.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class ProductProjection {

    private final ProductReadStore readStore;

    public ProductProjection(ProductReadStore readStore) {
        this.readStore = readStore;
    }

    @EventListener
    public void on(DomainEvents.ProductCreated event) {
        readStore.put(ProductView.of(event.id(), event.name(), event.priceCents(), event.stock()));
    }

    @EventListener
    public void on(DomainEvents.StockAdjusted event) {
        readStore.findById(event.id())
                .ifPresent(view -> readStore.put(view.withStock(event.newStock())));
    }

    @EventListener
    public void on(DomainEvents.PriceChanged event) {
        readStore.findById(event.id())
                .ifPresent(view -> readStore.put(view.withPrice(event.newPriceCents())));
    }
}
