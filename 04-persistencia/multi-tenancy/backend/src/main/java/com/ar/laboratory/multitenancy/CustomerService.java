package com.ar.laboratory.multitenancy;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lógica de clientes con aislamiento por tenant. Cada operación toma el tenant activo del
 * {@link TenantContext} (poblado desde {@code X-Tenant-ID}) y lo aplica: al crear, estampa el
 * {@code tenantId}; al leer, filtra por él. Así el mismo endpoint devuelve datos distintos por tenant.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class CustomerService {

    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    @Transactional(readOnly = true)
    public List<Customer> list() {
        String tenant = TenantContext.require();
        return customers.findByTenantId(tenant);
    }

    @Transactional
    public Customer create(String name, String email) {
        String tenant = TenantContext.require();
        return customers.save(new Customer(tenant, name, email));
    }

    @Transactional(readOnly = true)
    public Customer get(Long id) {
        String tenant = TenantContext.require();
        // findByIdAndTenantId evita que un tenant lea un cliente de otro aunque adivine el id.
        return customers.findByIdAndTenantId(id, tenant)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cliente " + id + " inexistente para el tenant " + tenant));
    }
}
