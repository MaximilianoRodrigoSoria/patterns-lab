package com.ar.laboratory.outbox.repo;

import com.ar.laboratory.outbox.domain.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public interface OrderRepository extends JpaRepository<OrderEntity, String> {
}
