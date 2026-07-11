package com.ar.laboratory.strangler.api;

import com.ar.laboratory.strangler.routing.MigrationRouter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Panel de migración: ver el estado y mover una operación entre legacy y modern en caliente,
 * para demostrar el corte incremental (cutover) sin desplegar de nuevo.
 *
 * <pre>
 *   GET  /admin/migration                                estado actual
 *   POST /admin/migrate?operation=catalog&target=modern  migra "catalog" al nuevo sistema
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
public class AdminController {

    private final MigrationRouter router;

    public AdminController(MigrationRouter router) {
        this.router = router;
    }

    @GetMapping("/admin/migration")
    public Map<String, String> state() {
        return router.state();
    }

    @PostMapping("/admin/migrate")
    public Map<String, String> migrate(@RequestParam String operation, @RequestParam String target) {
        router.migrate(operation, target);
        return router.state();
    }
}
