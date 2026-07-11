package com.ar.laboratory.clean.usecase.createproduct;

import com.ar.laboratory.clean.entities.Product;
import com.ar.laboratory.clean.usecase.port.ProductGateway;

import java.util.UUID;

/**
 * Interactor (Application Business Rules): implementa el caso de uso. Crea la entidad,
 * la guarda vía el gateway y entrega el resultado al output boundary (presenter).
 *
 * <p>Depende solo hacia adentro: entidades y puertos. No conoce web ni base de datos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class CreateProductInteractor implements CreateProductInputBoundary {

    private final ProductGateway gateway;

    public CreateProductInteractor(ProductGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public void execute(CreateProductRequest request, CreateProductOutputBoundary output) {
        Product product = new Product("P-" + UUID.randomUUID().toString().substring(0, 8),
                request.name(), request.priceCents());
        Product saved = gateway.save(product);
        output.present(new CreateProductResponse(saved.id(), saved.name(), saved.priceCents()));
    }
}
