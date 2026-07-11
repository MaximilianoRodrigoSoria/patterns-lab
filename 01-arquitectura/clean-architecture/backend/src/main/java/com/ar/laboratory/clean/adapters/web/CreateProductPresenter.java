package com.ar.laboratory.clean.adapters.web;

import com.ar.laboratory.clean.usecase.createproduct.CreateProductOutputBoundary;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductResponse;

import java.util.Locale;

/**
 * Presenter: implementa el output boundary. Transforma el response model (datos crudos) en
 * un {@link ProductViewModel} listo para la vista. Se crea uno por request en el controller.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class CreateProductPresenter implements CreateProductOutputBoundary {

    private ProductViewModel viewModel;

    @Override
    public void present(CreateProductResponse response) {
        String label = String.format(Locale.US, "$%,.2f", response.priceCents() / 100.0);
        this.viewModel = new ProductViewModel(response.id(), response.name(), label);
    }

    public ProductViewModel viewModel() {
        return viewModel;
    }
}
