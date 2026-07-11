package com.ar.laboratory.hexagonal.domain.port.out;

import com.ar.laboratory.hexagonal.domain.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Puerto de SALIDA (driven/output port): lo que la aplicación necesita del exterior
 * (persistencia). El dominio define la interfaz; un adaptador de salida la implementa.
 * Así el dominio no depende de la base de datos: la base depende del dominio.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface TaskRepository {

    Task save(Task task);

    Optional<Task> findById(String id);

    List<Task> findAll();
}
