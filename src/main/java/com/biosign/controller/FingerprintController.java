package com.biosign.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.biosign.dto.FingerprintRequestDTO;
import com.biosign.dto.FingerprintResponseDTO;
import com.biosign.service.FingerprintService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/fingerprint")
@CrossOrigin(origins = "*")
public class FingerprintController {

    @Autowired
    private FingerprintService fingerprintService;

    @PostMapping("/register")
    public ResponseEntity<FingerprintResponseDTO> registerFingerprint(
            @Valid @RequestBody FingerprintRequestDTO requestDTO) {

      //  System.out.println("===== Fingerprint Controller =====");
       // System.out.println("Template: " + requestDTO.getFingerprintTemplate());

        return ResponseEntity.ok(
                fingerprintService.registerFingerprint(requestDTO));
    }
}