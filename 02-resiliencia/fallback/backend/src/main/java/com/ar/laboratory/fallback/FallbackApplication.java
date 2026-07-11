package com.ar.laboratory.fallback;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo del patrón Fallback (degradación elegante).
 *
 * <p>Cuando la fuente primaria falla, en vez de devolver un error se ofrece una respuesta
 * alternativa: datos cacheados, un valor por defecto o una versión reducida. El usuario recibe
 * <b>algo útil</b> en lugar de un 500. Aquí se muestran tres niveles: personalizado → cache →
 * estático.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class FallbackApplication {

    public static void main(String[] args) {
        SpringApplication.run(FallbackApplication.class, args);
    }
}
