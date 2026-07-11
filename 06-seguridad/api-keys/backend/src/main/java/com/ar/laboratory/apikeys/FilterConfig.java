package com.ar.laboratory.apikeys;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registra el {@link ApiKeyFilter} mapeado SOLO a {@code /api/*}: así {@code /public} y los
 * endpoints de {@code actuator} quedan fuera del chequeo de API Key, y solo pagan el costo de
 * autenticación los endpoints que realmente lo necesitan.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<ApiKeyFilter> apiKeyFilterRegistration(ApiKeyStore store) {
        FilterRegistrationBean<ApiKeyFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new ApiKeyFilter(store));
        registration.addUrlPatterns("/api/*");
        registration.setName("apiKeyFilter");
        registration.setOrder(1);
        return registration;
    }
}
