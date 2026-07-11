package com.ar.laboratory.multitenancy;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * API de clientes multi-tenant. El mismo endpoint devuelve datos distintos según el header
 * {@code X-Tenant-ID}; sin ese header, responde 400.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    public record CustomerView(Long id, String tenantId, String name, String email) {
        static CustomerView of(Customer c) {
            return new CustomerView(c.getId(), c.getTenantId(), c.getName(), c.getEmail());
        }
    }

    public record CustomerRequest(String name, String email) {
    }

    @GetMapping
    public List<CustomerView> list() {
        return service.list().stream().map(CustomerView::of).toList();
    }

    @GetMapping("/{id}")
    public CustomerView get(@PathVariable Long id) {
        return CustomerView.of(service.get(id));
    }

    @PostMapping
    public CustomerView create(@RequestBody CustomerRequest req) {
        return CustomerView.of(service.create(req.name(), req.email()));
    }

    @ExceptionHandler(MissingTenantException.class)
    public ResponseEntity<Map<String, Object>> onMissingTenant(MissingTenantException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "missing_tenant", "detail", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> onNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "not_found", "detail", ex.getMessage()));
    }
}
