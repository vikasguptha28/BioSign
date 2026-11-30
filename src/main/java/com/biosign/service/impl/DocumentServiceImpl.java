package com.biosign.service.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.biosign.dto.DocumentDTO;
import com.biosign.entity.Document;
import com.biosign.entity.User;
import com.biosign.repository.DocumentRepository;
import com.biosign.repository.UserRepository;
import com.biosign.service.DocumentService;

@Service
public class DocumentServiceImpl
        implements DocumentService {

    private final DocumentRepository documentRepository;

    private final UserRepository userRepository;

    public DocumentServiceImpl(
            DocumentRepository documentRepository,
            UserRepository userRepository) {

        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
    }

    // ======================================================
    // UPLOAD DOCUMENT
    // ======================================================

    @Override
    public void uploadDocument(
            MultipartFile file,
            String documentType,
            String email) throws IOException {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "User not found"));

        // ===============================
        // Validate file
        // ===============================

        if (file == null || file.isEmpty()) {

            throw new RuntimeException(
                    "Please select a PDF file");
        }

        String originalFileName =
                file.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName
                        .toLowerCase()
                        .endsWith(".pdf")) {

            throw new RuntimeException(
                    "Only PDF files are allowed");
        }

        // ===============================
        // Calculate SHA-256
        // ===============================

        String documentHash =
                calculateSHA256(file.getBytes());

        // ===============================
        // Upload directory
        // ===============================

        String uploadDir =
                "src/main/resources/static/uploads/";

        File directory =
                new File(uploadDir);

        if (!directory.exists()) {
            directory.mkdirs();
        }

        // ===============================
        // Unique file name
        // ===============================

        String fileName =
                UUID.randomUUID()
                        + "_"
                        + originalFileName;

        Path path =
                Paths.get(uploadDir + fileName);

        Files.write(
                path,
                file.getBytes());

        // ===============================
        // Create Document
        // ===============================

        Document document =
                new Document();

        document.setDocumentName(
                originalFileName);

        document.setDocumentType(
                documentType);

        document.setDocumentPath(
                "/uploads/" + fileName);

        document.setDocumentHash(
                documentHash);

        document.setStatus("PENDING");

        document.setUploadedAt(
                LocalDateTime.now());

        document.setUser(user);

        // ===============================
        // Save
        // ===============================

        documentRepository.save(document);
    }

    // ======================================================
    // GET ALL USER DOCUMENTS
    // ======================================================

    @Override
    public List<DocumentDTO> getUserDocuments(
            String email) {

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"));

        List<Document> documents =
                documentRepository
                        .findByUserOrderByUploadedAtDesc(
                                user);

        return documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ======================================================
    // GET PENDING DOCUMENTS
    // ======================================================

    @Override
    public List<DocumentDTO> getPendingDocuments(
            String email) {

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"));

        List<Document> documents =
                documentRepository
                        .findByUserAndStatusOrderByUploadedAtDesc(
                                user,
                                "PENDING");

        return documents.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ======================================================
    // GET DOCUMENT BY ID
    // ======================================================

    @Override
    public DocumentDTO getDocumentById(
            Long id,
            String email) {

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"));

        Document document =
                documentRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Document not found"));

        // ===============================
        // Security check
        // ===============================

        if (document.getUser() == null ||
                !document.getUser()
                        .getId()
                        .equals(user.getId())) {

            throw new RuntimeException(
                    "You are not authorized to access this document");
        }

        return convertToDTO(document);
    }

    // ======================================================
    // CONVERT ENTITY TO DTO
    // ======================================================

    private DocumentDTO convertToDTO(
            Document document) {

        DocumentDTO dto =
                new DocumentDTO();

        dto.setId(document.getId());

        dto.setDocumentName(
                document.getDocumentName());

        dto.setDocumentType(
                document.getDocumentType());

        dto.setDocumentPath(
                document.getDocumentPath());

        dto.setStatus(
                document.getStatus());

        if (document.getUploadedAt() != null) {

            dto.setUploadedOn(
                    document.getUploadedAt()
                            .toLocalDate());

        } else {

            dto.setUploadedOn(
                    LocalDate.now());
        }

        return dto;
    }

    // ======================================================
    // SHA-256
    // ======================================================

    private String calculateSHA256(
            byte[] data) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256");

            byte[] hashBytes =
                    digest.digest(data);

            StringBuilder hexString =
                    new StringBuilder();

            for (byte b : hashBytes) {

                hexString.append(
                        String.format(
                                "%02x",
                                b));
            }

            return hexString.toString();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to calculate document SHA-256 hash",
                    e);
        }
    }
}