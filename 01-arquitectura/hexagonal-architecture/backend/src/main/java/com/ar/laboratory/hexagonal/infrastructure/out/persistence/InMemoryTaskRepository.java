package com.ar.laboratory.hexagonal.infrastructure.out.persistence;

import com.ar.laboratory.hexagonal.domain.model.Task;
import com.ar.laboratory.hexagonal.domain.port.out.TaskRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador de SALIDA (driven adapter): implementa el puerto {@link TaskRepository}. Es
 * intercambiable — se podría reemplazar por uno JPA sin tocar el dominio ni la aplicación.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Repository
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<String, Task> store = new ConcurrentHashMap<>();

    @Override
    public Task save(Task task) {
        store.put(task.id(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(store.values());
    }
}
