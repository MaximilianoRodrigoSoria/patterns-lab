package com.ar.laboratory.aopcache;

import com.ar.laboratory.aopcache.example.ProductResponse;
import com.ar.laboratory.aopcache.example.ProductService;
import com.ar.laboratory.aopcache.shared.CachingAspect;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que la segunda llamada con los mismos argumentos es un HIT: devuelve el mismo
 * objeto cacheado (mismo timestamp) sin recalcular, y sube el contador de hits.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootTest(properties = {"aop.cache.enabled=true"})
class CachingAspectTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private CachingAspect cachingAspect;

    @Test
    void segundaLlamadaEsCacheHit() {
        ProductResponse first = productService.findById(7L);
        ProductResponse second = productService.findById(7L);

        assertThat(second.computedAtMillis()).isEqualTo(first.computedAtMillis());
        assertThat(cachingAspect.getHits()).isGreaterThanOrEqualTo(1);
        assertThat(cachingAspect.getMisses()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void argumentosDistintosSonMissSeparados() {
        productService.findById(1L);
        productService.findById(2L);
        assertThat(cachingAspect.getEntries()).isGreaterThanOrEqualTo(2);
    }
}
