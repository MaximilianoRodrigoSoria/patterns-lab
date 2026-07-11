package com.ar.laboratory.eventdriven;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Tres <b>consumidores desacoplados</b> del mismo evento. Ninguno conoce a los otros ni al
 * productor: solo declaran interés en {@link OrderPlacedEvent} con {@code @EventListener}.
 *
 * <ul>
 *   <li><b>Facturación</b> y <b>stock</b>: síncronos (corren en el hilo del publisher).</li>
 *   <li><b>Notificación</b>: {@code @Async}, corre en otro hilo sin frenar al productor.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class OrderListeners {

    private final EventLog log;

    public OrderListeners(EventLog log) {
        this.log = log;
    }

    @EventListener
    public void onInvoicing(OrderPlacedEvent e) {
        log.record("facturacion", e.orderId(), "factura emitida por " + e.amountCents() + " centavos");
    }

    @EventListener
    public void onStock(OrderPlacedEvent e) {
        log.record("stock", e.orderId(), "inventario descontado para " + e.customer());
    }

    @Async
    @EventListener
    public void onNotification(OrderPlacedEvent e) {
        log.record("notificacion", e.orderId(), "email async enviado a " + e.customer());
    }
}
