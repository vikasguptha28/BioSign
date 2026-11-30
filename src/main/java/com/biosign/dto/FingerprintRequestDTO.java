package com.biosign.dto;

import jakarta.validation.constraints.NotBlank;

public class FingerprintRequestDTO {

    @NotBlank(message = "Fingerprint template is required")
    private String fingerprintTemplate;

    public FingerprintRequestDTO() {
    }

    public FingerprintRequestDTO(String fingerprintTemplate) {
        this.fingerprintTemplate = fingerprintTemplate;
    }

    public String getFingerprintTemplate() {
        return fingerprintTemplate;
    }

    public void setFingerprintTemplate(String fingerprintTemplate) {
        this.fingerprintTemplate = fingerprintTemplate;
    }
}
