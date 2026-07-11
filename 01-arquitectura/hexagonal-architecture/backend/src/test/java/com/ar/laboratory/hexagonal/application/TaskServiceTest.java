package com.ar.laboratory.hexagonal.application;

import com.ar.laboratory.hexagonal.domain.model.Task;
import com.ar.laboratory.hexagonal.domain.port.in.ManageTasksUseCase;
import com.ar.laboratory.hexagonal.infrastructure.out.persistence.InMemoryTaskRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * El dominio y la aplicación se testean SIN Spring ni web: se inyecta un adaptador de salida
 * en memoria. Esa testeabilidad es una de las grandes ventajas de hexagonal.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
class TaskServiceTest {

    private final ManageTasksUseCase useCase = new TaskService(new InMemoryTaskRepository());

    @Test
    void creaYCompletaTareas() {
        Task created = useCase.createTask("Estudiar hexagonal");
        assertThat(created.isDone()).isFalse();

        Task done = useCase.completeTask(created.id());
        assertThat(done.isDone()).isTrue();
        assertThat(useCase.listTasks()).hasSize(1);
    }

    @Test
    void rechazaTituloVacio() {
        assertThatThrownBy(() -> useCase.createTask("  "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void fallaAlCompletarInexistente() {
        assertThatThrownBy(() -> useCase.completeTask("no-existe"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("no encontrada");
    }
}
