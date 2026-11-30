package com.biosign.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.biosign.dto.DocumentDTO;
import com.biosign.service.DocumentService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(
            DocumentService documentService) {

        this.documentService = documentService;
    }

    // ======================================================
    // UPLOAD DOCUMENT
    // ======================================================

    @PostMapping("/upload")
    public ResponseEntity<String> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("documentType") String documentType,
            Authentication authentication)
            throws IOException {

        String email = authentication.getName();

        documentService.uploadDocument(
                file,
                documentType,
                email
        );

        return ResponseEntity.ok(
                "Document uploaded successfully"
        );
    }

    // ======================================================
    // GET USER DOCUMENTS
    // ======================================================

    @GetMapping
    public ResponseEntity<List<DocumentDTO>> getUserDocuments(
            Authentication authentication) {

        String email = authentication.getName();

        List<DocumentDTO> documents =
                documentService.getUserDocuments(email);

        return ResponseEntity.ok(documents);
    }

    // ======================================================
    // GET PENDING DOCUMENTS
    // ======================================================

    @GetMapping("/pending")
    public ResponseEntity<List<DocumentDTO>> getPendingDocuments(
            Authentication authentication) {

        String email = authentication.getName();

        List<DocumentDTO> documents =
                documentService.getPendingDocuments(email);

        return ResponseEntity.ok(documents);
    }

    // ======================================================
    // GET DOCUMENT BY ID
    // ======================================================

    @GetMapping("/details")
    public ResponseEntity<DocumentDTO> getDocumentById(
            @RequestParam("id") Long id,
            Authentication authentication) {

        String email = authentication.getName();

        DocumentDTO document =
                documentService.getDocumentById(
                        id,
                        email
                );

        return ResponseEntity.ok(document);
    }
}