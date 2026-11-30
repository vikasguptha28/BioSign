package com.biosign.dto;

import jakarta.validation.constraints.NotBlank;

public class SignatureRequestDTO {

    @NotBlank(message = "Signature style is required")
    private String signatureStyle;

    @NotBlank(message = "Preview image path is required")
    private String previewImagePath;

    public SignatureRequestDTO() {
    }

    public SignatureRequestDTO(String signatureStyle, String previewImagePath) {
        this.signatureStyle = signatureStyle;
        this.previewImagePath = previewImagePath;
    }

    public String getSignatureStyle() {
        return signatureStyle;
    }

    public void setSignatureStyle(String signatureStyle) {
        this.signatureStyle = signatureStyle;
    }

    public String getPreviewImagePath() {
        return previewImagePath;
    }

    public void setPreviewImagePath(String previewImagePath) {
        this.previewImagePath = previewImagePath;
    }
}