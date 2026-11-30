package com.biosign.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import com.biosign.dto.DocumentVerificationResponseDTO;

public interface DocumentVerificationService {

    DocumentVerificationResponseDTO verifyDocument(
            MultipartFile pdfFile
    ) throws IOException;
}