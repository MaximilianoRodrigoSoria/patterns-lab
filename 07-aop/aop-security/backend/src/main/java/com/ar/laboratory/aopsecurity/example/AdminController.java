package com.ar.laboratory.aopsecurity.example;

import com.ar.laboratory.aopsecurity.shared.RequiresRole;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST de demostracion del aspecto de seguridad. El rol viaja en el header
 * {@code X-Role} (simulando un token); el {@code RoleContextFilter} lo publica en el
 * ThreadLocal y el {@code RequiresRoleAspect} lo verifica.
 *
 * <ul>
 *   <li>GET  /api/v1/reports          -> publico: no lleva @RequiresRole, responde 200 a todos.</li>
 *   <li>POST /api/v1/admin/settings   -> protegido con @RequiresRole("ADMIN"): 200 si X-Role=ADMIN, 403 si no.</li>
 *   <li>GET  /api/v1/whoami           -> devuelve el rol resuelto para el request.</li>
 * </ul>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/api/v1/reports")
    public SettingsResponse reports() {
        return adminService.publicReports();
    }

    // Endpoint protegido: la anotacion esta en el service, pero podria estar aca tambien.
    @PostMapping("/api/v1/admin/settings")
    @RequiresRole("ADMIN")
    public SettingsResponse updateSettings(@RequestParam(defaultValue = "theme") String key,
                                           @RequestParam(defaultValue = "dark") String value) {
        return adminService.updateSettings(key, value);
    }

    @GetMapping("/api/v1/whoami")
    public SettingsResponse whoami() {
        return adminService.publicReports();
    }
}
