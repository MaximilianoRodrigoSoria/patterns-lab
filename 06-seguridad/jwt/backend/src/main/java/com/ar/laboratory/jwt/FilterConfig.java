package com.ar.laboratory.jwt;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra {@link JwtAuthFilter} explícitamente, mapeado únicamente a {@code /me}.
 *
 * <p>Usar un {@code FilterRegistrationBean} en lugar de anotar el filtro con
 * {@code @Component} es lo que permite acotar su alcance: sin esto, Spring Boot
 * aplicaría el filtro a "/*" y {@code /login} dejaría de ser público.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilter(JwtService jwtService) {
        FilterRegistrationBean<JwtAuthFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new JwtAuthFilter(jwtService));
        registration.addUrlPatterns("/me");
        registration.setName("jwtAuthFilter");
        return registration;
    }
}
