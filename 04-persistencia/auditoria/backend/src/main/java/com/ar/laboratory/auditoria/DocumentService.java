package com.ar.laboratory.auditoria;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de documentos. Fijate que NO toca los campos de auditoría: los llena JPA Auditing solo
 * al guardar (createdAt/createdBy en el insert, updatedAt/updatedBy en cada update).
 *
 * Autor: Maximiliano Rodrigo Soria - maximilianorodrigosoria@gmail.com - +54 9 11 2704-3256 - https://www.linkedin.com/in/soriamaximilianorodrigo/
 */
@Service
public class DocumentService {

    private final DocumentRepository documents;

    public DocumentService(DocumentRepository documents) {
        this.documents = documents;
    }

    @Transactional
    public Document create(String title, String content) {
        return documents.save(new Document(title, content));
    }

    @Transactional
    public Document update(Long id, String title, String content) {
        Document doc = documents.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Documento inexistente: " + id));
        doc.setTitle(title);
        doc.setContent(content);
        return documents.save(doc);
    }

    @Transactional(readOnly = true)
    public Document get(Long id) {
        return documents.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Documento inexistente: " + id));
    }
}
