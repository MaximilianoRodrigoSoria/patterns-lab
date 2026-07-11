package com.ar.laboratory.debezium;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Base de origen simulada. Cada operación deja en el "log" una entrada con el estado
 * <b>before</b> y <b>after</b> de la fila — justo lo que Debezium necesita para armar su evento.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class SourceDb {

    /** Entrada cruda del log: secuencia, operación SQL, pk, y las imágenes before/after. */
    public record RawChange(long seq, String sqlOp, String pk, String before, String after) {
    }

    private final Map<String, String> rows = new ConcurrentHashMap<>();
    private final List<RawChange> log = new CopyOnWriteArrayList<>();
    private final AtomicLong seq = new AtomicLong(0);

    public void insert(String id, String name, int priceCents) {
        String after = json(id, name, priceCents);
        String before = rows.put(id, after);
        log.add(new RawChange(seq.getAndIncrement(), "INSERT", id, before, after));
    }

    public void update(String id, String name, int priceCents) {
        String after = json(id, name, priceCents);
        String before = rows.put(id, after);
        log.add(new RawChange(seq.getAndIncrement(), "UPDATE", id, before, after));
    }

    public void delete(String id) {
        String before = rows.remove(id);
        log.add(new RawChange(seq.getAndIncrement(), "DELETE", id, before, null));
    }

    public List<RawChange> logSince(long fromSeq) {
        return log.stream().filter(c -> c.seq() >= fromSeq).toList();
    }

    private String json(String id, String name, int priceCents) {
        return "{\"id\":\"" + id + "\",\"name\":\"" + name + "\",\"priceCents\":" + priceCents + "}";
    }
}
