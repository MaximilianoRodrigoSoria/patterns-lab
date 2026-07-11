package com.ar.laboratory.pessimisticlock;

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
 * API de butacas. {@code POST /seats/{id}/reserve} reserva bajo bloqueo pesimista; devuelve 409
 * si la butaca ya estaba tomada.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/seats")
public class SeatController {

    private final SeatService service;
    private final SeatRepository seats;

    public SeatController(SeatService service, SeatRepository seats) {
        this.service = service;
        this.seats = seats;
    }

    public record SeatView(String id, String section, boolean reserved, String reservedBy) {
        static SeatView of(Seat s) {
            return new SeatView(s.getId(), s.getSection(), s.isReserved(), s.getReservedBy());
        }
    }

    public record ReserveRequest(String customer) {
    }

    @GetMapping
    public List<SeatView> list() {
        return seats.findAll().stream().map(SeatView::of).toList();
    }

    @GetMapping("/{id}")
    public SeatView get(@PathVariable String id) {
        return SeatView.of(service.get(id));
    }

    @PostMapping("/{id}/reserve")
    public SeatView reserve(@PathVariable String id, @RequestBody ReserveRequest req) {
        return SeatView.of(service.reserve(id, req.customer()));
    }

    @ExceptionHandler(SeatAlreadyReservedException.class)
    public ResponseEntity<Map<String, Object>> onReserved(SeatAlreadyReservedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("error", "seat_taken", "detail", ex.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> onNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "not_found", "detail", ex.getMessage()));
    }
}
