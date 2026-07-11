package com.ar.laboratory.auditoria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Demo de Auditoría automática con JPA Auditing.
 *
 * <p>{@code @EnableJpaAuditing} activa el llenado automático de {@code @CreatedDate},
 * {@code @LastModifiedDate}, {@code @CreatedBy} y {@code @LastModifiedBy}. El "quién" lo aporta un
 * {@link AuditorAware} que toma el usuario del contexto (header {@code X-User}). Así cada fila
 * registra sola cuándo y quién la creó/modificó, sin ensuciar la lógica de negocio.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class AuditoriaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuditoriaApplication.class, args);
    }
}
