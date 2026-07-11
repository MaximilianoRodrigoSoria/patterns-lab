package com.ar.laboratory.clean.usecase;

import com.ar.laboratory.clean.adapters.persistence.InMemoryProductGateway;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductInteractor;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductOutputBoundary;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductRequest;
import com.ar.laboratory.clean.usecase.createproduct.CreateProductResponse;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * El caso de uso se testea sin web ni Spring: se le pasa un gateway en memoria y un output
 * boundary de prueba que captura el response model.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class CreateProductInteractorTest {

    private final CreateProductInteractor interactor = new CreateProductInteractor(new InMemoryProductGateway());

    @Test
    void creaElProductoYEntregaElResponseAlOutputBoundary() {
        AtomicReference<CreateProductResponse> captured = new AtomicReference<>();
        CreateProductOutputBoundary output = captured::set;

        interactor.execute(new CreateProductRequest("Teclado", 1599900), output);

        assertThat(captured.get()).isNotNull();
        assertThat(captured.get().name()).isEqualTo("Teclado");
        assertThat(captured.get().priceCents()).isEqualTo(1599900);
        assertThat(captured.get().id()).startsWith("P-");
    }

    @Test
    void aplicaLasReglasDeLaEntidad() {
        CreateProductOutputBoundary output = r -> { };
        assertThatThrownBy(() -> interactor.execute(new CreateProductRequest("Teclado", 0), output))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
