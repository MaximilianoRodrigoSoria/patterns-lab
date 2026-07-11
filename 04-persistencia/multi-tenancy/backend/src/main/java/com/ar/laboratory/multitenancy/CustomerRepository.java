package com.ar.laboratory.multitenancy;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio de clientes. Toda lectura filtra por {@code tenantId}: nunca se devuelven datos de
 * otro tenant (aislamiento por columna discriminadora).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByTenantId(String tenantId);

    Optional<Customer> findByIdAndTenantId(Long id, String tenantId);
}
