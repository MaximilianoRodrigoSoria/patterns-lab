package com.ar.laboratory.cdc;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * "Base de datos" de productos: cada operación de datos escribe en el store Y deja una entrada
 * en el {@link ChangeLog}. En un sistema real esto lo hace la base internamente en su WAL/binlog;
 * acá lo hacemos explícito para mostrar de dónde salen los cambios que CDC captura.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Repository
public class ProductRepository {

    private final Map<String, String> store = new ConcurrentHashMap<>();
    private final ChangeLog changeLog;

    public ProductRepository(ChangeLog changeLog) {
        this.changeLog = changeLog;
    }

    public void insert(String id, String name, int priceCents) {
        String after = json(id, name, priceCents);
        store.put(id, after);
        changeLog.append("INSERT", "products", id, after);
    }

    public void update(String id, String name, int priceCents) {
        String after = json(id, name, priceCents);
        store.put(id, after);
        changeLog.append("UPDATE", "products", id, after);
    }

    public void delete(String id) {
        store.remove(id);
        changeLog.append("DELETE", "products", id, null);
    }

    private String json(String id, String name, int priceCents) {
        return "{\"id\":\"" + id + "\",\"name\":\"" + name + "\",\"priceCents\":" + priceCents + "}";
    }
}
