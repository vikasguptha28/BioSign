package com.biosign.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.biosign.service.PdfSignService;

@RestController
@RequestMapping("/api/pdf")
@CrossOrigin(origins = "*")
public class PdfSignController {

    @Autowired
    private PdfSignService pdfSignService;

    @PostMapping("/sign")
    public ResponseEntity<InputStreamResource> signPdf(
            @RequestParam("pdf") MultipartFile pdf,
            @RequestParam("pageNumber") int pageNumber,
            @RequestParam("x") float x,
            @RequestParam("y") float y,
            @RequestParam("width") float width,
            @RequestParam("height") float height) {

        try {

            // Create upload directory
            File uploadDir = new File(System.getProperty("user.dir"), "uploads");

            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Save uploaded PDF
            File pdfFile = new File(
                    uploadDir,
                    System.currentTimeMillis() + "_" + pdf.getOriginalFilename());

            try (InputStream inputStream = pdf.getInputStream()) {
                Files.copy(
                        inputStream,
                        pdfFile.toPath(),
                        StandardCopyOption.REPLACE_EXISTING);
            }

            // Sign PDF using logged-in user's saved signature
            String signedPdfPath = pdfSignService.signPdf(
                    pageNumber,
                    x,
                    y,
                    width,
                    height,
                    pdfFile.getAbsolutePath());

            File signedFile = new File(signedPdfPath);

            InputStreamResource resource =
                    new InputStreamResource(
                            new FileInputStream(signedFile));

            return ResponseEntity.ok()
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=signed_document.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(signedFile.length())
                    .body(resource);

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.internalServerError().build();
        }
    }
}