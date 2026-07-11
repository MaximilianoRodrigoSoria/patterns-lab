package com.ar.laboratory.debezium;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Conector Debezium simulado: lee el log de la base y produce eventos con el <b>envelope</b> de
 * Debezium. Mapea la operación SQL al código de Debezium: INSERT→"c" (create), UPDATE→"u",
 * DELETE→"d"; y arma {@code before}/{@code after} + {@code source}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class DebeziumConnector {

    /** Evento con el formato de Debezium (simplificado). */
    public record DebeziumEvent(String op, String before, String after, String source) {
    }

    private final SourceDb db;
    private volatile long offset = 0;
    private final List<DebeziumEvent> topic = new CopyOnWriteArrayList<>();

    public DebeziumConnector(SourceDb db) {
        this.db = db;
    }

    /** Lee lo nuevo del log y produce los eventos Debezium. Devuelve cuántos produjo. */
    public synchronized int captureOnce() {
        List<SourceDb.RawChange> batch = db.logSince(offset);
        for (SourceDb.RawChange c : batch) {
            String op = switch (c.sqlOp()) {
                case "INSERT" -> "c";
                case "UPDATE" -> "u";
                case "DELETE" -> "d";
                default -> "?";
            };
            String source = "{\"connector\":\"demo\",\"table\":\"products\",\"lsn\":" + c.seq() + "}";
            topic.add(new DebeziumEvent(op, c.before(), c.after(), source));
            offset = c.seq() + 1;
        }
        return batch.size();
    }

    @Scheduled(fixedDelay = 1000)
    public void capture() {
        captureOnce();
    }

    public List<DebeziumEvent> topic() {
        return List.copyOf(topic);
    }
}
