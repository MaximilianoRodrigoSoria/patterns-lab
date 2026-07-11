package com.ar.laboratory.hexagonal.infrastructure.in.web;

import com.ar.laboratory.hexagonal.domain.model.Task;
import com.ar.laboratory.hexagonal.domain.port.in.ManageTasksUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Adaptador de ENTRADA (driving adapter): traduce HTTP a llamadas al puerto de entrada.
 * Depende de {@link ManageTasksUseCase} (la interfaz), no del servicio concreto.
 *
 * <pre>
 *   POST /api/v1/tasks              crea una tarea
 *   POST /api/v1/tasks/{id}/done    la marca completada
 *   GET  /api/v1/tasks              lista las tareas
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final ManageTasksUseCase useCase;

    public TaskController(ManageTasksUseCase useCase) {
        this.useCase = useCase;
    }

    public record CreateTaskRequest(String title) {
    }

    public record TaskResponse(String id, String title, boolean done) {
        static TaskResponse from(Task t) {
            return new TaskResponse(t.id(), t.title(), t.isDone());
        }
    }

    @PostMapping
    public TaskResponse create(@RequestBody CreateTaskRequest req) {
        return TaskResponse.from(useCase.createTask(req.title()));
    }

    @PostMapping("/{id}/done")
    public TaskResponse complete(@PathVariable String id) {
        return TaskResponse.from(useCase.completeTask(id));
    }

    @GetMapping
    public List<TaskResponse> list() {
        return useCase.listTasks().stream().map(TaskResponse::from).toList();
    }
}
