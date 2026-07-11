package com.ar.laboratory.auditoria;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * API de documentos. La respuesta expone los campos de auditoría para ver cómo se llenan solos
 * según el header {@code X-User} enviado en cada request.
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService service;
    private final DocumentRepository documents;

    public DocumentController(DocumentService service, DocumentRepository documents) {
        this.service = service;
        this.documents = documents;
    }

    public record DocumentView(Long id, String title, String content,
                               Instant createdAt, Instant updatedAt,
                               String createdBy, String updatedBy) {
        static DocumentView of(Document d) {
            return new DocumentView(d.getId(), d.getTitle(), d.getContent(),
                    d.getCreatedAt(), d.getUpdatedAt(), d.getCreatedBy(), d.getUpdatedBy());
        }
    }

    public record DocumentRequest(String title, String content) {
    }

    @GetMapping
    public List<DocumentView> list() {
        return documents.findAll().stream().map(DocumentView::of).toList();
    }

    @GetMapping("/{id}")
    public DocumentView get(@PathVariable Long id) {
        return DocumentView.of(service.get(id));
    }

    @PostMapping
    public DocumentView create(@RequestBody DocumentRequest req) {
        return DocumentView.of(service.create(req.title(), req.content()));
    }

    @PutMapping("/{id}")
    public DocumentView update(@PathVariable Long id, @RequestBody DocumentRequest req) {
        return DocumentView.of(service.update(id, req.title(), req.content()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> onNotFound(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "not_found", "detail", ex.getMessage()));
    }
}
