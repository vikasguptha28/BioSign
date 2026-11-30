package com.biosign.service.impl;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.biosign.entity.Signature;
import com.biosign.entity.User;
import com.biosign.repository.SignatureRepository;
import com.biosign.repository.UserRepository;
import com.biosign.service.PdfSignService;

@Service
public class PdfSignServiceImpl implements PdfSignService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SignatureRepository signatureRepository;

    @Override
    public String signPdf(
            int pageNumber,
            float x,
            float y,
            float width,
            float height,
            String pdfPath) throws IOException {

        // ==========================================
        // 1. Get logged-in user
        // ==========================================

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new RuntimeException(
                    "User not authenticated");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // ==========================================
        // 2. Get user's saved BioSign signature
        // ==========================================

        Signature signature =
                signatureRepository.findByUser(user)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Signature not found"));

        String signatureImagePath =
                signature.getSignatureImage();

        if (signatureImagePath == null ||
                signatureImagePath.isBlank()) {

            throw new RuntimeException(
                    "Signature image not found");
        }

        // ==========================================
        // 3. Locate signature image
        // ==========================================

        File signatureFile;

        if (signatureImagePath.startsWith("/")) {

            signatureFile = new File(
                    System.getProperty("user.dir"),
                    "src/main/resources/static"
                            + signatureImagePath);

        } else {

            signatureFile =
                    new File(signatureImagePath);
        }

        if (!signatureFile.exists()) {

            throw new RuntimeException(
                    "Signature image not found: "
                            + signatureFile.getAbsolutePath());
        }

        // ==========================================
        // 4. Locate uploaded PDF
        // ==========================================

        File pdfFile = new File(pdfPath);

        if (!pdfFile.exists()) {

            throw new RuntimeException(
                    "PDF file not found: "
                            + pdfFile.getAbsolutePath());
        }

        // ==========================================
        // 5. Load PDF
        // ==========================================

        try (PDDocument document =
                     Loader.loadPDF(pdfFile)) {

            // ==========================================
            // 6. Validate page
            // ==========================================

            if (pageNumber < 1 ||
                    pageNumber > document.getNumberOfPages()) {

                throw new RuntimeException(
                        "Invalid page number: "
                                + pageNumber);
            }

            PDPage page =
                    document.getPage(pageNumber - 1);

            // ==========================================
            // 7. Load signature image
            // ==========================================

            PDImageXObject image =
                    PDImageXObject.createFromFile(
                            signatureFile.getAbsolutePath(),
                            document);

            // ==========================================
            // 8. Signature dimensions
            // ==========================================

            float targetWidth = 120;

            float aspectRatio =
                    (float) image.getHeight()
                            / image.getWidth();

            float targetHeight =
                    targetWidth * aspectRatio;

            // ==========================================
            // 9. Convert PDF.js coordinates
            //    Top-left → PDFBox bottom-left
            // ==========================================

            float pageHeight =
                    page.getMediaBox().getHeight();

            float pageWidth =
                    page.getMediaBox().getWidth();

            float pdfX =
                    x - (targetWidth / 2);

            float pdfY =
                    pageHeight
                            - y
                            - (targetHeight / 2);

            // ==========================================
            // 10. Keep signature inside page
            // ==========================================

            if (pdfX < 0) {
                pdfX = 0;
            }

            if (pdfY < 0) {
                pdfY = 0;
            }

            if (pdfX > pageWidth - targetWidth) {

                pdfX =
                        pageWidth - targetWidth;
            }

            if (pdfY > pageHeight - targetHeight) {

                pdfY =
                        pageHeight - targetHeight;
            }

            // ==========================================
            // 11. Draw signature
            // ==========================================

            try (PDPageContentStream contentStream =
                         new PDPageContentStream(
                                 document,
                                 page,
                                 PDPageContentStream.AppendMode.APPEND,
                                 true,
                                 true)) {

                contentStream.drawImage(
                        image,
                        pdfX,
                        pdfY,
                        targetWidth,
                        targetHeight);
            }

            // ==========================================
            // 12. Create signing timestamp
            // ==========================================

            LocalDateTime signedTimestamp =
                    LocalDateTime.now();

            // ==========================================
            // 13. BioSign PDF metadata
            // ==========================================

            PDDocumentInformation info =
                    document.getDocumentInformation();

            // Standard PDF metadata
            info.setAuthor("BioSign");

            info.setProducer(
                    "BioSign Universal Biometric "
                            + "Signature System");

            info.setCreator(
                    "BioSign PDF Signing Engine");

            info.setTitle(
                    "BioSign Signed Document");

            // ==========================================
            // BioSign verification marker
            // ==========================================

            info.setCustomMetadataValue(
                    "BioSign",
                    "true");

            info.setCustomMetadataValue(
                    "BioSign-Version",
                    "1.0");

            info.setCustomMetadataValue(
                    "BioSign-SignatureId",
                    signature.getSignatureId());

            info.setCustomMetadataValue(
                    "BioSign-UserId",
                    user.getId().toString());

            info.setCustomMetadataValue(
                    "BioSign-SignerName",
                    user.getFullName());

            info.setCustomMetadataValue(
                    "BioSign-SignerEmail",
                    user.getEmail());

            info.setCustomMetadataValue(
                    "BioSign-SignatureStyle",
                    signature.getSignatureStyle());

            info.setCustomMetadataValue(
                    "BioSign-SignatureHash",
                    signature.getSignatureHash());

            info.setCustomMetadataValue(
                    "BioSign-SignedTimestamp",
                    signedTimestamp.toString());

            info.setCustomMetadataValue(
                    "BioSign-Timezone",
                    ZoneId.systemDefault().toString());

            info.setCustomMetadataValue(
                    "BioSign-VerificationMethod",
                    "Fingerprint Biometric Signature");

            info.setCustomMetadataValue(
                    "BioSign-VerificationStatus",
                    "SIGNED");

            // ==========================================
            // Document information
            // ==========================================

            info.setCustomMetadataValue(
                    "BioSign-DocumentName",
                    pdfFile.getName());

            info.setCustomMetadataValue(
                    "BioSign-PageNumber",
                    String.valueOf(pageNumber));

            info.setCustomMetadataValue(
                    "BioSign-Position",
                    "X=" + pdfX + ",Y=" + pdfY);

            // ==========================================
            // Important verification marker
            // ==========================================

            info.setCustomMetadataValue(
                    "BioSign-MetadataVersion",
                    "1");

            // ==========================================
            // 14. Create output directory
            // ==========================================

            File outputDir =
                    new File(
                            System.getProperty("user.dir"),
                            "signed-pdfs");

            if (!outputDir.exists()) {

                outputDir.mkdirs();
            }

            // ==========================================
            // 15. Create signed PDF
            // ==========================================

            File outputFile =
                    new File(
                            outputDir,
                            "signed_"
                                    + System.currentTimeMillis()
                                    + ".pdf");

            // ==========================================
            // 16. Save PDF
            // ==========================================

            document.save(outputFile);

            // ==========================================
            // 17. Return signed PDF path
            // ==========================================

            return outputFile.getAbsolutePath();
        }
    }
}