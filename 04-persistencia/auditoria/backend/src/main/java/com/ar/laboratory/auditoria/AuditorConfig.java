package com.ar.laboratory.auditoria;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

/**
 * Define el {@link AuditorAware}: le dice a JPA Auditing quién es el usuario actual para llenar
 * {@code @CreatedBy}/{@code @LastModifiedBy}. Toma el valor del {@link UserContext} (header
 * {@code X-User}); si no hay usuario, cae a {@code "system"}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
public class AuditorConfig {

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> Optional.ofNullable(UserContext.get()).or(() -> Optional.of("system"));
    }
}
