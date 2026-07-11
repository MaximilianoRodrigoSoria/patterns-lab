package com.ar.laboratory.eventdriven;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del paradigma <b>orientado a eventos</b> (event-driven): un <b>productor</b> publica un
 * hecho ocurrido ({@link OrderPlacedEvent}) en un <b>bus de eventos en proceso</b> y varios
 * <b>consumidores</b> desacoplados reaccionan sin conocerse entre sí.
 *
 * <p>Se usa el bus embebido de Spring: {@code ApplicationEventPublisher} para publicar y
 * {@code @EventListener} para suscribirse. El productor no llama a facturación, stock ni
 * notificación: solo anuncia "se creó un pedido" y quien esté interesado reacciona
 * (acoplamiento débil). Con {@code @Async} la reacción puede ser asíncrona.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class EventDrivenApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventDrivenApplication.class, args);
    }
}
