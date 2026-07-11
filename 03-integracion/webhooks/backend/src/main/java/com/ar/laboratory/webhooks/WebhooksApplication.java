package com.ar.laboratory.webhooks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Webhooks: notificaciones HTTP salientes hacia un endpoint del cliente cuando ocurre
 * un evento. La demo incluye el <b>emisor</b> (firma el payload con HMAC-SHA256) y el
 * <b>receptor</b> (verifica la firma) en la misma app, para mostrar el flujo end-to-end.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class WebhooksApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebhooksApplication.class, args);
    }
}
