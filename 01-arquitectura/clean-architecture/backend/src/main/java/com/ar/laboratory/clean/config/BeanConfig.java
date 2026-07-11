package com.ar.laboratory.clean.config;

import com.ar.laboratory.clean.usecase.createproduct.CreateProductInputBoundary;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductInteractor;
import com.ar.laboratory.clean.usecase.port.ProductGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wiring (Frameworks & Drivers): el único lugar que arma el interactor con su gateway. Las
 * entidades y los casos de uso quedan libres de Spring.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Configuration
public class BeanConfig {

    @Bean
    public CreateProductInputBoundary createProductInputBoundary(ProductGateway gateway) {
        return new CreateProductInteractor(gateway);
    }
}
