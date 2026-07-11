package com.ar.laboratory.hexagonal.application;

import com.ar.laboratory.hexagonal.domain.model.Task;
import com.ar.laboratory.hexagonal.domain.port.in.ManageTasksUseCase;
import com.ar.laboratory.hexagonal.domain.port.out.TaskRepository;

import java.util.List;
import java.util.UUID;

/**
 * Servicio de aplicación: implementa el puerto de entrada y orquesta el dominio usando el
 * puerto de salida. Depende de <b>interfaces</b> (puertos), nunca de adaptadores concretos.
 *
 * <p>No lleva anotaciones de Spring: el wiring se hace en la capa de infraestructura
 * ({@code BeanConfig}), para que el núcleo quede libre del framework.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public class TaskService implements ManageTasksUseCase {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Override
    public Task createTask(String title) {
        Task task = new Task("T-" + UUID.randomUUID().toString().substring(0, 8), title);
        return repository.save(task);
    }

    @Override
    public Task completeTask(String id) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tarea no encontrada: " + id));
        task.complete();
        return repository.save(task);
    }

    @Override
    public List<Task> listTasks() {
        return repository.findAll();
    }
}
