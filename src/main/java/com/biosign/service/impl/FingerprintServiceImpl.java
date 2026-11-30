package com.biosign.service.impl;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.biosign.dto.FingerprintRequestDTO;
import com.biosign.dto.FingerprintResponseDTO;
import com.biosign.entity.Fingerprint;
import com.biosign.entity.User;
import com.biosign.exception.UserNotFoundException;
import com.biosign.repository.FingerprintRepository;
import com.biosign.repository.UserRepository;
import com.biosign.service.FingerprintService;
import com.biosign.util.HashUtil;

@Service
public class FingerprintServiceImpl implements FingerprintService {

    @Autowired
    private FingerprintRepository fingerprintRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public FingerprintResponseDTO registerFingerprint(FingerprintRequestDTO requestDTO) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new RuntimeException("User is not authenticated");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        // Validate fingerprint template
        if (requestDTO == null
                || requestDTO.getFingerprintTemplate() == null
                || requestDTO.getFingerprintTemplate().isBlank()) {

            throw new RuntimeException("Fingerprint template is missing");
        }

        String fingerprintHash =
                HashUtil.generateSHA256(
                        email + "_" + requestDTO.getFingerprintTemplate());

        // Create or update fingerprint
        Fingerprint fingerprint = fingerprintRepository.findByUser(user)
                .orElse(new Fingerprint());

        fingerprint.setUser(user);
        fingerprint.setFingerprintTemplate(requestDTO.getFingerprintTemplate());
        fingerprint.setFingerprintHash(fingerprintHash);
        fingerprint.setStatus("ACTIVE");

        if (fingerprint.getCreatedAt() == null) {
            fingerprint.setCreatedAt(LocalDateTime.now());
        }

        fingerprint.setUpdatedAt(LocalDateTime.now());

        fingerprintRepository.save(fingerprint);

        FingerprintResponseDTO response =
                new FingerprintResponseDTO();

        response.setFingerprintId(fingerprint.getId());
        response.setUserId(user.getId());
        response.setFingerprintHash(fingerprintHash);
        response.setStatus(fingerprint.getStatus());
        response.setMessage("Fingerprint registered successfully.");

        return response;
    }
}