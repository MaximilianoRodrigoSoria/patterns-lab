package com.ar.laboratory.clean.adapters.web;

import com.ar.laboratory.clean.entities.Product;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductInputBoundary;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductRequest;
import com.ar.laboratory.clean.usecase.port.ProductGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

/**
 * Controller (Interface Adapter): traduce HTTP al caso de uso. En el POST crea un presenter,
 * dispara el interactor por el input boundary y devuelve el view model que armó el presenter.
 *
 * <p>Nota: el request HTTP ({@code CreateProductHttpRequest}) es distinto del request model
 * del caso de uso ({@code CreateProductRequest}) — cada capa tiene su propio modelo.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final CreateProductInputBoundary createProduct;
    private final ProductGateway gateway;

    public ProductController(CreateProductInputBoundary createProduct, ProductGateway gateway) {
        this.createProduct = createProduct;
        this.gateway = gateway;
    }

    public record CreateProductHttpRequest(String name, int priceCents) {
    }

    @PostMapping
    public ProductViewModel create(@RequestBody CreateProductHttpRequest body) {
        CreateProductPresenter presenter = new CreateProductPresenter();
        createProduct.execute(new CreateProductRequest(body.name(), body.priceCents()), presenter);
        return presenter.viewModel();
    }

    @GetMapping
    public List<ProductViewModel> list() {
        return gateway.findAll().stream().map(this::toView).toList();
    }

    private ProductViewModel toView(Product p) {
        return new ProductViewModel(p.id(), p.name(),
                String.format(Locale.US, "$%,.2f", p.priceCents() / 100.0));
    }
}
