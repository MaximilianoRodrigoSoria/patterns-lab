package com.ar.laboratory.hexagonal.domain.model;

/**
 * Modelo de dominio. Es POJO puro: NO depende de Spring, JPA ni web. El dominio es el
 * centro del hexágono y no conoce a los adaptadores.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class Task {

    private final String id;
    private final String title;
    private boolean done;

    public Task(String id, String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("El titulo no puede estar vacio");
        }
        this.id = id;
        this.title = title;
        this.done = false;
    }

    public void complete() {
        this.done = true;
    }

    public String id() {
        return id;
    }

    public String title() {
        return title;
    }

    public boolean isDone() {
        return done;
    }
}
