package com.ar.laboratory.saga;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Saga (orquestación) con transacciones compensatorias.
 *
 * <p>Un pedido se procesa como una secuencia de transacciones locales
 * (pago → inventario → envío). Si un paso falla, el orquestador compensa en orden inverso
 * los pasos ya completados, dejando el sistema en un estado consistente sin usar un commit
 * distribuido (2PC).</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class SagaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SagaApplication.class, args);
    }
}
