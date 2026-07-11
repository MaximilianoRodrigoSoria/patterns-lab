package com.ar.laboratory.eventsourcing.api;

import com.ar.laboratory.eventsourcing.domain.AccountService;
import com.ar.laboratory.eventsourcing.domain.AccountView;
import com.ar.laboratory.eventsourcing.events.StoredEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API de la cuenta event-sourced.
 *
 * <pre>
 *   POST /api/v1/accounts                    abre una cuenta         -> { id }
 *   POST /api/v1/accounts/{id}/deposit       deposita               (amountCents)
 *   POST /api/v1/accounts/{id}/withdraw      extrae                 (amountCents)
 *   GET  /api/v1/accounts/{id}               estado actual (replay)
 *   GET  /api/v1/accounts/{id}/events        log de eventos (fuente de verdad)
 *   GET  /api/v1/accounts/{id}?at=2          estado hasta la versión 2 (time-travel)
 * </pre>
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Dtos.CreatedResponse> open(@RequestBody Dtos.OpenAccountRequest req) {
        String id = service.open(req.owner());
        return ResponseEntity.accepted().body(new Dtos.CreatedResponse(id));
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<Void> deposit(@PathVariable String id, @RequestBody Dtos.AmountRequest req) {
        service.deposit(id, req.amountCents());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<Void> withdraw(@PathVariable String id, @RequestBody Dtos.AmountRequest req) {
        service.withdraw(id, req.amountCents());
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{id}")
    public AccountView state(@PathVariable String id, @RequestParam(required = false) Long at) {
        return at != null ? service.stateAt(id, at) : service.state(id);
    }

    @GetMapping("/{id}/events")
    public List<StoredEvent> events(@PathVariable String id) {
        return service.history(id);
    }
}
