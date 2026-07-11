package com.ar.laboratory.kafka.broker;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Broker en memoria: cada topic es un <b>log append-only</b> de registros con offset creciente.
 * Reproduce la idea central de Kafka: los eventos no se borran al consumirse; cada consumidor
 * lleva su propio offset y puede releer desde donde quiera.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class Broker {

    /** Un registro del log: offset, key (para orden/partición) y value. */
    public record TopicRecord(long offset, String key, String value, Instant timestamp) {
    }

    private final Map<String, List<TopicRecord>> topics = new ConcurrentHashMap<>();

    /** Publica (append) al final del log del topic y devuelve el offset asignado. */
    public synchronized long publish(String topic, String key, String value) {
        List<TopicRecord> log = topics.computeIfAbsent(topic, t -> new CopyOnWriteArrayList<>());
        long offset = log.size();
        log.add(new TopicRecord(offset, key, value, Instant.now()));
        return offset;
    }

    /** Devuelve los registros con offset >= fromOffset (lo que un consumidor aún no leyó). */
    public List<TopicRecord> poll(String topic, long fromOffset) {
        return topics.getOrDefault(topic, List.of()).stream()
                .filter(r -> r.offset() >= fromOffset)
                .toList();
    }

    public List<TopicRecord> log(String topic) {
        return List.copyOf(topics.getOrDefault(topic, List.of()));
    }
}
