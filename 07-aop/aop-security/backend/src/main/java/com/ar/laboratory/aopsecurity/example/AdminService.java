package com.ar.laboratory.aopsecurity.example;

import com.ar.laboratory.aopsecurity.shared.CurrentRole;
import com.ar.laboratory.aopsecurity.shared.RequiresRole;
import org.springframework.stereotype.Service;

/**
 * Logica de negocio. Notese que NO contiene ningun {@code if (rol != ADMIN)}: la
 * autorizacion la impone el aspecto a partir de la anotacion {@link RequiresRole}.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class AdminService {

    /** Operacion sensible: solo un ADMIN puede ejecutarla. El aspecto lo garantiza. */
    @RequiresRole("ADMIN")
    public SettingsResponse updateSettings(String key, String value) {
        return new SettingsResponse(
                "admin/settings",
                CurrentRole.get(),
                "Configuracion '%s' actualizada a '%s' por un ADMIN.".formatted(key, value));
    }

    /** Operacion abierta: cualquier rol puede leer los reportes publicos. */
    public SettingsResponse publicReports() {
        return new SettingsResponse(
                "reports",
                CurrentRole.get(),
                "Reporte publico visible para cualquier rol.");
    }
}
