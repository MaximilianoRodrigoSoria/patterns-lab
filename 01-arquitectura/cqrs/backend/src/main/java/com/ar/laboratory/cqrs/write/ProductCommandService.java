package com.ar.laboratory.cqrs.write;

import com.ar.laboratory.cqrs.events.DomainEvents;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Lado COMANDO: procesa las intenciones de cambio, aplica las invariantes sobre el
 * aggregate, persiste en el write store y publica el evento de dominio correspondiente.
 *
 * <p>Clave de CQRS: este servicio NO devuelve vistas para pantallas; solo confirma el
 * cambio. Las consultas van por el otro lado (read model), desacoplado por eventos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class ProductCommandService {

    private final ProductWriteStore writeStore;
    private final ApplicationEventPublisher events;

    public ProductCommandService(ProductWriteStore writeStore, ApplicationEventPublisher events) {
        this.writeStore = writeStore;
        this.events = events;
    }

    public String handle(Commands.CreateProduct cmd) {
        String id = "P-" + UUID.randomUUID().toString().substring(0, 8);
        Product product = new Product(id, cmd.name(), cmd.priceCents(), cmd.stock());
        writeStore.save(product);
        events.publishEvent(new DomainEvents.ProductCreated(id, cmd.name(), cmd.priceCents(), cmd.stock()));
        return id;
    }

    public void handle(Commands.AdjustStock cmd) {
        Product product = load(cmd.id());
        product.adjustStock(cmd.delta());
        writeStore.save(product);
        events.publishEvent(new DomainEvents.StockAdjusted(cmd.id(), cmd.delta(), product.getStock()));
    }

    public void handle(Commands.ChangePrice cmd) {
        Product product = load(cmd.id());
        product.changePrice(cmd.newPriceCents());
        writeStore.save(product);
        events.publishEvent(new DomainEvents.PriceChanged(cmd.id(), product.getPriceCents()));
    }

    private Product load(String id) {
        return writeStore.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + id));
    }
}
