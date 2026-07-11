package com.ar.laboratory.aopcache.example;

import com.ar.laboratory.aopcache.shared.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Simula una consulta costosa (una query pesada o un llamado a otro servicio) con un sleep.
 * NO conoce nada de cache: la anotacion {@link Cacheable} + el aspecto se encargan.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class ProductService {

    /** Metodo caro: la primera vez tarda ~1.2s; la segunda la resuelve la cache al instante. */
    @Cacheable(namespace = "product")
    public ProductResponse findById(long id) {
        sleep(1200);
        return new ProductResponse(id, "Producto-" + id, (int) (1000 + id * 37), System.currentTimeMillis());
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
