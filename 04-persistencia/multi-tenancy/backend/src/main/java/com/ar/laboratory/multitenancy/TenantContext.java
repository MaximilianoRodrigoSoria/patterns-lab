package com.ar.laboratory.multitenancy;

/**
 * Contexto por-hilo con el tenant de la request. Lo puebla {@link TenantFilter} desde el header
 * {@code X-Tenant-ID} y lo consumen el servicio y el repositorio para aislar los datos.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(String tenant) {
        CURRENT.set(tenant);
    }

    public static String get() {
        return CURRENT.get();
    }

    /** Exige que haya un tenant activo; si falta el header, la request no puede continuar. */
    public static String require() {
        String tenant = CURRENT.get();
        if (tenant == null || tenant.isBlank()) {
            throw new MissingTenantException("Falta el header X-Tenant-ID en la request.");
        }
        return tenant;
    }

    public static void clear() {
        CURRENT.remove();
    }
}
