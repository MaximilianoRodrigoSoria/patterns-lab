package com.ar.laboratory.optimisticlock;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * API de cuentas. El PUT recibe la versión leída y devuelve 409 Conflict si otra escritura
 * ya avanzó la versión (bloqueo optimista).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService service;
    private final AccountRepository accounts;

    public AccountController(AccountService service, AccountRepository accounts) {
        this.service = service;
        this.accounts = accounts;
    }

    public record AccountView(Long id, String owner, long balanceCents, long version) {
        static AccountView of(Account a) {
            return new AccountView(a.getId(), a.getOwner(), a.getBalanceCents(), a.getVersion());
        }
    }

    public record UpdateBalanceRequest(long balanceCents, long version) {
    }

    @GetMapping
    public List<AccountView> list() {
        return accounts.findAll().stream().map(AccountView::of).toList();
    }

    @GetMapping("/{id}")
    public AccountView get(@PathVariable Long id) {
        return AccountView.of(service.get(id));
    }

    @PutMapping("/{id}")
    public AccountView update(@PathVariable Long id, @RequestBody UpdateBalanceRequest req) {
        return AccountView.of(service.updateBalance(id, req.balanceCents(), req.version()));
    }

    /** Versión enviada obsoleta (precondición explícita) -> 409. */
    @ExceptionHandler(StaleVersionException.class)
    public ResponseEntity<Map<String, Object>> onStale(StaleVersionException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "version_conflict", "detail", ex.getMessage()));
    }

    /** Conflicto detectado por Hibernate al hacer flush (WHERE version = ?) -> 409. */
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> onOptimistic(ObjectOptimisticLockingFailureException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "optimistic_lock", "detail",
                        "La fila cambió durante la transacción. Reintentá con la versión actual."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> onNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "not_found", "detail", ex.getMessage()));
    }
}
