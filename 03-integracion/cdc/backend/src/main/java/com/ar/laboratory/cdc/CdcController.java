package com.ar.laboratory.cdc;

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
 * API de la demo. Hacés cambios de datos y consultás el flujo de cambios que capturó CDC.
 *
 * <pre>
 *   POST   /products/{id}?name=Teclado&price=1500   INSERT
 *   PUT    /products/{id}?name=Teclado&price=1300   UPDATE
 *   DELETE /products/{id}                            DELETE
 *   GET    /cdc/changes?since=0                      el flujo de eventos de cambio (CDC)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class CdcController {

    private final ProductRepository repo;
    private final ChangeLog changeLog;

    public CdcController(ProductRepository repo, ChangeLog changeLog) {
        this.repo = repo;
        this.changeLog = changeLog;
    }

    @PostMapping("/products/{id}")
    public Map<String, Object> insert(@PathVariable String id, @RequestParam String name, @RequestParam int price) {
        repo.insert(id, name, price);
        return Map.of("op", "INSERT", "id", id);
    }

    @PutMapping("/products/{id}")
    public Map<String, Object> update(@PathVariable String id, @RequestParam String name, @RequestParam int price) {
        repo.update(id, name, price);
        return Map.of("op", "UPDATE", "id", id);
    }

    @DeleteMapping("/products/{id}")
    public Map<String, Object> delete(@PathVariable String id) {
        repo.delete(id);
        return Map.of("op", "DELETE", "id", id);
    }

    @GetMapping("/cdc/changes")
    public List<ChangeLog.ChangeEvent> changes(@RequestParam(defaultValue = "0") long since) {
        return changeLog.since(since);
    }
}
