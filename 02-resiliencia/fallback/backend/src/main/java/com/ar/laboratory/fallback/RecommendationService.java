package com.ar.laboratory.fallback;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Degradación elegante en tres niveles:
 * <ol>
 *   <li><b>personalized</b>: la fuente primaria (si responde, además cachea el resultado).</li>
 *   <li><b>cache</b>: la última respuesta buena guardada para ese usuario.</li>
 *   <li><b>static</b>: un top genérico, siempre disponible.</li>
 * </ol>
 * El resultado incluye {@code source} para ver qué nivel respondió.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class RecommendationService {

    private static final List<String> STATIC_TOP = List.of("Top: Teclado", "Top: Mouse", "Top: Auriculares");

    private final PersonalizedRecommender primary;
    private final Map<String, List<String>> cache = new ConcurrentHashMap<>();

    public RecommendationService(PersonalizedRecommender primary) {
        this.primary = primary;
    }

    public Map<String, Object> recommend(String user) {
        try {
            List<String> recs = primary.recommend(user);
            cache.put(user, recs); // guarda la última buena para futuros fallbacks
            return Map.of("source", "personalized", "items", recs);
        } catch (RuntimeException primaryFailed) {
            List<String> cached = cache.get(user);
            if (cached != null) {
                return Map.of("source", "cache", "items", cached);
            }
            return Map.of("source", "static", "items", STATIC_TOP);
        }
    }
}
