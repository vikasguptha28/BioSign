package com.biosign.service;

import java.util.List;

import com.biosign.dto.SignatureRequestDTO;
import com.biosign.dto.SignatureResponseDTO;
import com.biosign.dto.SignatureStyleDTO;

public interface SignatureService {

    List<SignatureStyleDTO> generateSignatureStyles();

    SignatureResponseDTO saveSelectedSignature(
            String email,
            SignatureRequestDTO requestDTO);
}