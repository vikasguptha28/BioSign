package com.biosign.service;

import com.biosign.dto.FingerprintRequestDTO;
import com.biosign.dto.FingerprintResponseDTO;

public interface FingerprintService {

    // Register Fingerprint
    FingerprintResponseDTO registerFingerprint(FingerprintRequestDTO requestDTO);

}
