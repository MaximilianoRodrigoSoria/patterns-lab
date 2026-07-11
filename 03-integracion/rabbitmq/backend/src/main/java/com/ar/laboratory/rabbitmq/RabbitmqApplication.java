package com.ar.laboratory.rabbitmq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de los conceptos de RabbitMQ con un broker en memoria (auto-contenido): un
 * <b>exchange</b> enruta mensajes a <b>queues</b> según <b>bindings</b> y una <b>routing key</b>.
 * A diferencia de Kafka, el mensaje se <b>quita</b> de la cola al consumirse (smart broker).
 *
 * <p>En producción sería RabbitMQ + spring-amqp; acá el foco está en los conceptos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class RabbitmqApplication {

    public static void main(String[] args) {
        SpringApplication.run(RabbitmqApplication.class, args);
    }
}
