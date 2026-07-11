package com.ar.laboratory.multitenancy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Demo de Multi-tenancy por columna discriminadora ({@code tenant_id}).
 *
 * <p>Varios clientes (tenants) comparten la misma base y tabla; cada fila lleva un {@code tenantId}.
 * Un {@link TenantContext} (ThreadLocal) se puebla desde el header {@code X-Tenant-ID} y todas las
 * consultas filtran por ese tenant. Resultado: el mismo endpoint devuelve datos distintos según el
 * tenant, con aislamiento lógico entre ellos.</p>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@SpringBootApplication
public class MultiTenancyApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiTenancyApplication.class, args);
    }
}
