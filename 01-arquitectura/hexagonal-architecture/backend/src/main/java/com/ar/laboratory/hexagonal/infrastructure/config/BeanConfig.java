package com.ar.laboratory.hexagonal.infrastructure.config;

import com.ar.laboratory.hexagonal.application.TaskService;
import com.ar.laboratory.hexagonal.domain.port.in.ManageTasksUseCase;
import com.ar.laboratory.hexagonal.domain.port.out.TaskRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring en la capa de infraestructura: acá (y solo acá) se conoce a Spring. El núcleo
 * (dominio + aplicación) queda libre del framework. Se inyecta el puerto de salida
 * (adaptador de persistencia) en el servicio de aplicación.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
public class BeanConfig {

    @Bean
    public ManageTasksUseCase manageTasksUseCase(TaskRepository repository) {
        return new TaskService(repository);
    }
}
