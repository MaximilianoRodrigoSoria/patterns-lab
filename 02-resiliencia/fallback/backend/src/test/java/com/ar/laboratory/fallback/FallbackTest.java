package com.ar.laboratory.fallback;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica los tres niveles de degradación: personalizado (y cachea), cache cuando la primaria
 * cae, y estático cuando no hay nada cacheado.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class FallbackTest {

    private final PersonalizedRecommender primary = new PersonalizedRecommender();
    private final RecommendationService service = new RecommendationService(primary);

    @Test
    void degradaDePersonalizadoACacheYAEstatico() {
        // 1) primaria OK -> personalized, y queda cacheado para "maxi"
        assertThat(service.recommend("maxi").get("source")).isEqualTo("personalized");

        // 2) primaria cae -> usa la cache de "maxi"
        primary.setDown(true);
        assertThat(service.recommend("maxi").get("source")).isEqualTo("cache");

        // 3) usuario sin cache y primaria caída -> estático
        assertThat(service.recommend("nuevo").get("source")).isEqualTo("static");
    }
}
