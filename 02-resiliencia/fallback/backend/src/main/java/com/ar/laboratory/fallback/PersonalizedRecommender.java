package com.ar.laboratory.fallback;

import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Fuente PRIMARIA: recomendaciones personalizadas (costosas, pueden fallar). Con {@code down}
 * en true, simula que el motor de personalización está caído.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class PersonalizedRecommender {

    private volatile boolean down = false;

    public List<String> recommend(String user) {
        if (down) {
            throw new IllegalStateException("motor de personalización caído (simulado)");
        }
        return List.of("Para vos " + user + ": Teclado", "Mouse gamer", "Monitor 4K");
    }

    public void setDown(boolean down) {
        this.down = down;
    }

    public boolean isDown() {
        return down;
    }
}
