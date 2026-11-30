package com.biosign.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.biosign.dto.SignatureRequestDTO;
import com.biosign.dto.SignatureResponseDTO;
import com.biosign.dto.SignatureStyleDTO;
import com.biosign.entity.Fingerprint;
import com.biosign.entity.Signature;
import com.biosign.entity.User;
import com.biosign.exception.UserNotFoundException;
import com.biosign.repository.FingerprintRepository;
import com.biosign.repository.SignatureRepository;
import com.biosign.repository.UserRepository;
import com.biosign.service.SignatureService;
import com.biosign.util.HashUtil;
import com.biosign.util.SignatureEngine;

@Service
public class SignatureServiceImpl implements SignatureService {

    @Autowired
    private SignatureRepository signatureRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FingerprintRepository fingerprintRepository;

    @Override
    public List<SignatureStyleDTO> generateSignatureStyles() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        return SignatureEngine.generateSignatureStyles(user.getFullName());
    }

    @Override
    public SignatureResponseDTO saveSelectedSignature(
            String email,
            SignatureRequestDTO requestDTO) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        Fingerprint fingerprint = fingerprintRepository.findByUser(user)
                .orElseThrow(() ->
                        new RuntimeException("Fingerprint not registered"));

        // Check if signature already exists
        Signature signature = signatureRepository.findByUser(user)
                .orElse(null);

        boolean isNew = (signature == null);

        // Generate signature ID only for new signatures
        String signatureId;

        if (isNew) {
            signatureId = "SIG-" + UUID.randomUUID().toString()
                    .replace("-", "")
                    .substring(0, 10)
                    .toUpperCase();

            signature = new Signature();
            signature.setSignatureId(signatureId);
            signature.setUser(user);
            signature.setFingerprint(fingerprint);
            signature.setCreatedAt(LocalDateTime.now());

        } else {
            signatureId = signature.getSignatureId();
        }

        // Generate signature hash
        String signatureHash = HashUtil.generateSHA256(
                fingerprint.getFingerprintHash()
                        + requestDTO.getSignatureStyle());

        // Generate signature image
     // Generate signature image
        String imagePath;

        try {
            imagePath = SignatureEngine.generateSignatureImage(
                    signatureId,
                    requestDTO.getPreviewImagePath());

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(
                    "Failed to generate signature image", e);
        }

        // Update signature
        signature.setSignatureStyle(requestDTO.getSignatureStyle());
        signature.setSignatureImage(imagePath);
        signature.setSignatureHash(signatureHash);
        signature.setStatus("ACTIVE");
        signature.setUpdatedAt(LocalDateTime.now());

        signatureRepository.save(signature);

        // Response
        SignatureResponseDTO response = new SignatureResponseDTO();
        response.setSignatureId(signatureId);
        response.setSignatureStyle(requestDTO.getSignatureStyle());
        response.setSignatureHash(signatureHash);
        response.setStatus("ACTIVE");

        if (isNew) {
            response.setMessage("Signature created successfully.");
        } else {
            response.setMessage("Signature updated successfully.");
        }

        return response;
    }
}