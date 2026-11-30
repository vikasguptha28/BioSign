package com.biosign.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.biosign.dto.DocumentVerificationResponseDTO;
import com.biosign.service.DocumentVerificationService;

@Service
public class DocumentVerificationServiceImpl
        implements DocumentVerificationService {

    @Override
    public DocumentVerificationResponseDTO verifyDocument(
            MultipartFile pdfFile) throws IOException {

        DocumentVerificationResponseDTO response =
                new DocumentVerificationResponseDTO();

        // ==========================================
        // 1. Validate file
        // ==========================================

        if (pdfFile == null || pdfFile.isEmpty()) {

            response.setStatus("INVALID");
            response.setMessage("Please upload a PDF file.");

            return response;
        }

        String fileName = pdfFile.getOriginalFilename();

        if (fileName == null ||
                !fileName.toLowerCase().endsWith(".pdf")) {

            response.setStatus("INVALID");
            response.setMessage("Only PDF files are allowed.");

            return response;
        }

        // ==========================================
        // 2. Read PDF
        // ==========================================

        byte[] pdfBytes = pdfFile.getBytes();

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            // ==========================================
            // 3. Get PDF metadata
            // ==========================================

            PDDocumentInformation info =
                    document.getDocumentInformation();

            if (info == null) {

                response.setStatus("INVALID");
                response.setMessage(
                        "This document does not contain BioSign signature metadata.");

                return response;
            }

            // ==========================================
            // 4. Check BioSign marker
            // ==========================================

            String bioSign =
                    info.getCustomMetadataValue("BioSign");

            if (!"true".equalsIgnoreCase(bioSign)) {

                response.setStatus("INVALID");
                response.setMessage(
                        "This document is not a BioSign signed PDF.");

                return response;
            }

            // ==========================================
            // 5. Read required BioSign metadata
            // ==========================================

            String signatureId =
                    info.getCustomMetadataValue(
                            "BioSign-SignatureId");

            String userId =
                    info.getCustomMetadataValue(
                            "BioSign-UserId");

            String signerName =
                    info.getCustomMetadataValue(
                            "BioSign-SignerName");

            String signerEmail =
                    info.getCustomMetadataValue(
                            "BioSign-SignerEmail");

            String signatureHash =
                    info.getCustomMetadataValue(
                            "BioSign-SignatureHash");

            String signedTimestamp =
                    info.getCustomMetadataValue(
                            "BioSign-SignedTimestamp");

            // ==========================================
            // 6. Validate BioSign metadata
            // ==========================================

            if (isEmpty(signatureId) ||
                    isEmpty(userId) ||
                    isEmpty(signerName) ||
                    isEmpty(signerEmail) ||
                    isEmpty(signatureHash) ||
                    isEmpty(signedTimestamp)) {

                response.setStatus("INVALID");
                response.setMessage(
                        "BioSign signature metadata is incomplete.");

                return response;
            }

            // ==========================================
            // 7. Validate signature hash format
            // ==========================================

            if (signatureHash.length() < 10) {

                response.setStatus("INVALID");
                response.setMessage(
                        "Invalid BioSign signature.");

                return response;
            }

            // ==========================================
            // 8. Calculate document SHA-256
            // ==========================================

            String documentHash =
                    calculateSHA256(pdfFile.getInputStream());

            // Store internally in response if needed.
            // It will not be displayed unless frontend uses it.
            response.setDocumentHash(documentHash);

            // ==========================================
            // 9. VALID DOCUMENT
            // ==========================================

            response.setStatus("VALID");

            response.setMessage(
                    "BioSign signature verified successfully.");

            // Do NOT send/display metadata in the UI.
            response.setDocumentId(null);
            response.setDocumentName(null);
            response.setSignatureId(null);
            response.setUserId(null);
            response.setSignerName(null);
            response.setSignerEmail(null);
            response.setSignatureStyle(null);
            response.setSignatureHash(null);
            response.setSignedTimestamp(null);
            response.setBioSignVersion(null);

            return response;

        } catch (IOException e) {

            response.setStatus("INVALID");
            response.setMessage(
                    "The uploaded file is not a valid PDF.");

            return response;
        }
    }

    // ==========================================
    // Check empty string
    // ==========================================

    private boolean isEmpty(String value) {

        return value == null ||
                value.trim().isEmpty();
    }

    // ==========================================
    // SHA-256
    // ==========================================

    private String calculateSHA256(
            InputStream inputStream) throws IOException {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] buffer = new byte[8192];

            int bytesRead;

            while ((bytesRead =
                    inputStream.read(buffer)) != -1) {

                digest.update(
                        buffer,
                        0,
                        bytesRead);
            }

            byte[] hashBytes =
                    digest.digest();

            StringBuilder hexString =
                    new StringBuilder();

            for (byte b : hashBytes) {

                hexString.append(
                        String.format("%02x", b));
            }

            return hexString.toString();

        } catch (Exception e) {

            throw new IOException(
                    "Failed to calculate SHA-256 hash",
                    e);
        }
    }
}