package com.biosign.controller;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.biosign.dto.DocumentVerificationResponseDTO;
import com.biosign.service.DocumentVerificationService;

@RestController
@RequestMapping("/api/verify")
public class DocumentVerificationController {

    private final DocumentVerificationService documentVerificationService;

    public DocumentVerificationController(
            DocumentVerificationService documentVerificationService) {

        this.documentVerificationService =
                documentVerificationService;
    }


    // ======================================================
    // VERIFY ANY BIO SIGNED PDF
    // ======================================================

    @PostMapping("/document")
    public ResponseEntity<DocumentVerificationResponseDTO> verifyDocument(

            @RequestParam("pdfFile")
            MultipartFile pdfFile)

            throws IOException {


        DocumentVerificationResponseDTO response =
                documentVerificationService
                        .verifyDocument(pdfFile);


        return ResponseEntity.ok(response);
    }
}