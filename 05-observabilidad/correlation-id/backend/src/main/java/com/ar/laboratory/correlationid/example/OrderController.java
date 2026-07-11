package com.ar.laboratory.correlationid.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * Endpoint de entrada. Crea un pedido y, en el medio, llama al servicio de inventario.
 *
 * <p>Los tres logs (este controller, el inventario downstream y la respuesta) comparten el
 * mismo correlation-id, ya sea generado por el filtro o recibido en el header de la request.</p>
 *
 * <p>Probar:
 * <pre>
 *   curl -i -X POST http://localhost:8080/api/v1/orders          # id autogenerado
 *   curl -i -X POST http://localhost:8080/api/v1/orders \
 *        -H "X-Correlation-Id: mi-trace-123"                       # id provisto por el cliente
 * </pre>
 * y observar el mismo id en todas las líneas de log y en el header de respuesta.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final RestClient downstreamRestClient;
    private final String downstreamBaseUrl;

    public OrderController(RestClient downstreamRestClient,
                           @Value("${demo.downstream-base-url:http://localhost:8080}") String downstreamBaseUrl) {
        this.downstreamRestClient = downstreamRestClient;
        this.downstreamBaseUrl = downstreamBaseUrl;
    }

    @PostMapping("/api/v1/orders")
    public Map<String, Object> createOrder() {
        log.info("Creando pedido");

        @SuppressWarnings("unchecked")
        Map<String, Object> stock = downstreamRestClient.get()
                .uri(downstreamBaseUrl + "/internal/inventory")
                .retrieve()
                .body(Map.class);

        log.info("Pedido creado; stock disponible={}", stock != null ? stock.get("available") : "desconocido");
        return Map.of("orderId", "ORD-9001", "status", "CREATED", "inventory", stock);
    }
}
