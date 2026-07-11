package com.ar.laboratory.aopmetrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Demo auto-contenida del patron AOP aplicado a metricas / timing.
 *
 * <p>La anotacion propia {@code @Timed} marca los metodos a medir; un {@code @Aspect} con
 * advice {@code @Around} cronometra la duracion y cuenta las invocaciones de cada metodo.
 * Las metricas agregadas (conteo, total, promedio y maximo por metodo) se exponen en
 * {@code GET /metrics-aop}, sin que el codigo de negocio toque un cronometro.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class AopMetricsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AopMetricsApplication.class, args);
    }
}
