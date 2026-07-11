package com.ar.laboratory.hexagonal.domain.port.in;

import com.ar.laboratory.hexagonal.domain.model.Task;

import java.util.List;

/**
 * Puerto de ENTRADA (driving/input port): lo que la aplicación ofrece al mundo exterior.
 * Los adaptadores de entrada (ej. el controller REST) dependen de esta interfaz, no de la
 * implementación. Vive en el dominio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface ManageTasksUseCase {

    Task createTask(String title);

    Task completeTask(String id);

    List<Task> listTasks();
}
