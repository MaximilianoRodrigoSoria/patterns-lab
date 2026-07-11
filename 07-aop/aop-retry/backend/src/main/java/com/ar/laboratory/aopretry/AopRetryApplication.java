package com.ar.laboratory.aopretry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Demo auto-contenida del patron AOP aplicado a reintentos declarativos.
 *
 * <p>La anotacion propia {@code @Retryable(maxAttempts = 3)} marca los metodos que deben
 * reintentarse ante un fallo transitorio; un {@code @Aspect} con advice {@code @Around}
 * ejecuta el metodo, y si lanza una excepcion espera un pequeno backoff y vuelve a intentar
 * hasta agotar los intentos. El codigo de negocio no tiene ningun bucle de retry.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AopRetryApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopRetryApplication.class, args);
    }
}
