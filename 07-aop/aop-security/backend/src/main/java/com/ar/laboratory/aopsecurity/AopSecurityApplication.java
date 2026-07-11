package com.ar.laboratory.aopsecurity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Demo auto-contenida del patron AOP aplicado a control de acceso declarativo.
 *
 * <p>La anotacion {@code @RequiresRole("ADMIN")} marca los metodos protegidos y un
 * {@code @Aspect} con advice {@code @Before} verifica el rol actual (resuelto del header
 * {@code X-Role} y guardado en un ThreadLocal) antes de dejar ejecutar el metodo. Si el
 * rol no alcanza, lanza 403 y el metodo de negocio nunca corre.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AopSecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopSecurityApplication.class, args);
    }
}
