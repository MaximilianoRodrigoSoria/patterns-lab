package com.ar.laboratory.multitenancy;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Precarga clientes de dos tenants (acme y globex) para demostrar el aislamiento ni bien levanta.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final CustomerRepository customers;

    public DataSeeder(CustomerRepository customers) {
        this.customers = customers;
    }

    @Override
    public void run(String... args) {
        customers.save(new Customer("acme", "Maxi (ACME)", "maxi@acme.com"));
        customers.save(new Customer("acme", "Ana (ACME)", "ana@acme.com"));
        customers.save(new Customer("globex", "Juan (Globex)", "juan@globex.com"));
    }
}
