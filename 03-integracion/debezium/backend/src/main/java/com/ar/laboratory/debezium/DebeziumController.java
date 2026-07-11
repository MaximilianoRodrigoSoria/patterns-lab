package com.ar.laboratory.debezium;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * API de la demo.
 *
 * <pre>
 *   POST   /products/{id}?name=&price=   INSERT (op "c")
 *   PUT    /products/{id}?name=&price=   UPDATE (op "u")
 *   DELETE /products/{id}                 DELETE (op "d")
 *   GET    /debezium/events               eventos con envelope Debezium {op, before, after, source}
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class DebeziumController {

    private final SourceDb db;
    private final DebeziumConnector connector;

    public DebeziumController(SourceDb db, DebeziumConnector connector) {
        this.db = db;
        this.connector = connector;
    }

    @PostMapping("/products/{id}")
    public Map<String, Object> insert(@PathVariable String id, @RequestParam String name, @RequestParam int price) {
        db.insert(id, name, price);
        return Map.of("op", "INSERT", "id", id);
    }

    @PutMapping("/products/{id}")
    public Map<String, Object> update(@PathVariable String id, @RequestParam String name, @RequestParam int price) {
        db.update(id, name, price);
        return Map.of("op", "UPDATE", "id", id);
    }

    @DeleteMapping("/products/{id}")
    public Map<String, Object> delete(@PathVariable String id) {
        db.delete(id);
        return Map.of("op", "DELETE", "id", id);
    }

    @GetMapping("/debezium/events")
    public List<DebeziumConnector.DebeziumEvent> events() {
        connector.captureOnce(); // asegura capturar lo último al consultar
        return connector.topic();
    }
}
