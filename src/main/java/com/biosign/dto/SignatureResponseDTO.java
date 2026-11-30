package com.biosign.dto;

public class SignatureResponseDTO {

    private String signatureId;
    private String signatureStyle;
    private String signatureHash;
    private String status;
    private String message;

    public SignatureResponseDTO() {
    }

    public String getSignatureId() {
        return signatureId;
    }

    public void setSignatureId(String signatureId) {
        this.signatureId = signatureId;
    }

    public String getSignatureStyle() {
        return signatureStyle;
    }

    public void setSignatureStyle(String signatureStyle) {
        this.signatureStyle = signatureStyle;
    }

    public String getSignatureHash() {
        return signatureHash;
    }

    public void setSignatureHash(String signatureHash) {
        this.signatureHash = signatureHash;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}