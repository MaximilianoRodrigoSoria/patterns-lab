package com.ar.laboratory.correlationid.shared.correlation;

import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configura un {@link RestClient} que <b>propaga</b> el correlation-id hacia los servicios
 * downstream. El interceptor lee el id del MDC (que puso el {@link CorrelationIdFilter}) y
 * lo agrega como header {@code X-Correlation-Id} en cada llamada saliente.
 *
 * <p>Así, una request que atraviesa varios microservicios comparte un mismo id de punta a
 * punta, y se puede reconstruir el recorrido completo en el agregador de logs.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
public class DownstreamClientConfig {

    @Bean
    public RestClient downstreamRestClient(RestClient.Builder builder) {
        return builder
                .requestInterceptor((request, body, execution) -> {
                    String correlationId = MDC.get(CorrelationId.MDC_KEY);
                    if (correlationId != null && !correlationId.isBlank()) {
                        request.getHeaders().add(CorrelationId.HEADER, correlationId);
                    }
                    return execution.execute(request, body);
                })
                .build();
    }
}
