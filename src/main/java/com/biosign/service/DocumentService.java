package com.biosign.service;

import java.io.IOException;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.biosign.dto.DocumentDTO;

public interface DocumentService {

    void uploadDocument(
            MultipartFile file,
            String documentType,
            String email)
            throws IOException;

    List<DocumentDTO> getUserDocuments(
            String email);

    List<DocumentDTO> getPendingDocuments(
            String email);

    DocumentDTO getDocumentById(
            Long id,
            String email);
}