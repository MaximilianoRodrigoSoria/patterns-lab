package com.ar.laboratory.saga.engine;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Construye el orquestador a partir de todos los {@link SagaStep} registrados como beans.
 * Spring inyecta la lista respetando la anotación {@code @Order} de cada paso, por lo que
 * el orden de la saga se define declarativamente en cada paso.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
public class SagaConfig {

    @Bean
    public SagaOrchestrator sagaOrchestrator(List<SagaStep> steps) {
        return new SagaOrchestrator(steps);
    }
}
