package com.biosign.controller;


import java.util.List;
//import com.biosign.entity.User;
import com.biosign.repository.UserRepository;
//import org.springframework.security.core.Authentication;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.biosign.dto.SignatureRequestDTO;
import com.biosign.dto.SignatureResponseDTO;
import com.biosign.dto.SignatureStyleDTO;
import com.biosign.entity.User;
import com.biosign.service.SignatureService;
//import com.biosign.util.SignatureEngine;
import com.biosign.util.SignatureEngine;
@RestController
@RequestMapping("/api/signature")
@CrossOrigin(origins = "*")
public class SignatureController {

    private final SignatureService signatureService;
    private final UserRepository userRepository;

    @Autowired
    public SignatureController(SignatureService signatureService,
                               UserRepository userRepository) {
        this.signatureService = signatureService;
        this.userRepository = userRepository;
    }

    @GetMapping("/styles")
    public ResponseEntity<List<SignatureStyleDTO>> generateSignatureStyles(
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<SignatureStyleDTO> styles =
                SignatureEngine.generateSignatureStyles(user.getFullName());

        return ResponseEntity.ok(styles);
    }

    @PostMapping("/save")
    public ResponseEntity<SignatureResponseDTO> saveSignature(
            @RequestBody SignatureRequestDTO requestDTO,
            Authentication authentication) {

        String email = authentication.getName();

        SignatureResponseDTO response =
                signatureService.saveSelectedSignature(email, requestDTO);

        return ResponseEntity.ok(response);
    }
}