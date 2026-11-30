package com.biosign.service.impl;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biosign.dto.DashboardDTO;
import com.biosign.entity.Signature;
import com.biosign.entity.User;
import com.biosign.repository.DocumentRepository;
import com.biosign.repository.SignatureRepository;
import com.biosign.repository.UserRepository;
import com.biosign.service.DashboardService;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SignatureRepository signatureRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Override
    public DashboardDTO getDashboardByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        DashboardDTO dto = new DashboardDTO();

        // User information
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());

        // Member since
        if (user.getCreatedAt() != null) {
            dto.setMemberSince(
                    user.getCreatedAt()
                            .format(DateTimeFormatter.ofPattern("MMM yyyy")));
        } else {
            dto.setMemberSince("Aug 2026");
        }

        // Dashboard statistics
        dto.setTotalDocuments((int) documentRepository.countByUser(user));

        dto.setVerifiedDocuments(
                (int) documentRepository.countByUserAndStatus(user, "VERIFIED"));

        dto.setPendingDocuments(
                (int) documentRepository.countByUserAndStatus(user, "PENDING"));

        // Recent documents
        dto.setRecentDocuments(
                documentRepository.findTop5ByUserOrderByUploadedAtDesc(user));

        // Signature information
     // Signature information
        Optional<Signature> signature = signatureRepository.findByUser(user);

        if (signature.isPresent()) {
            dto.setSignatureVersion(signature.get().getSignatureStyle());
            dto.setSignatureImagePath(signature.get().getSignatureImage());
        } else {
            dto.setSignatureVersion("Not Registered");
            dto.setSignatureImagePath(null);
        }
        return dto;
    }
}