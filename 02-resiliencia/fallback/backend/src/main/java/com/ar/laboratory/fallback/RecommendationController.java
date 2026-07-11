package com.ar.laboratory.fallback;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * API de la demo.
 *
 * <pre>
 *   GET  /recommendations?user=maxi     recomienda (con degradación por niveles)
 *   POST /primary/down?value=true|false  prende/apaga la caída de la fuente primaria
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class RecommendationController {

    private final RecommendationService service;
    private final PersonalizedRecommender primary;

    public RecommendationController(RecommendationService service, PersonalizedRecommender primary) {
        this.service = service;
        this.primary = primary;
    }

    @GetMapping("/recommendations")
    public Map<String, Object> recommend(@RequestParam(defaultValue = "maxi") String user) {
        return service.recommend(user);
    }

    @PostMapping("/primary/down")
    public Map<String, Object> down(@RequestParam boolean value) {
        primary.setDown(value);
        return Map.of("primaryDown", primary.isDown());
    }
}
