package com.biosign.dto;

public class FingerprintResponseDTO {

    private Long fingerprintId;
    private Long userId;
    private String fingerprintHash;
    private String status;
    private String message;

    public FingerprintResponseDTO() {
    }

    public FingerprintResponseDTO(Long fingerprintId, Long userId,
                                  String fingerprintHash,
                                  String status,
                                  String message) {
        this.fingerprintId = fingerprintId;
        this.userId = userId;
        this.fingerprintHash = fingerprintHash;
        this.status = status;
        this.message = message;
    }

    public Long getFingerprintId() {
        return fingerprintId;
    }

    public void setFingerprintId(Long fingerprintId) {
        this.fingerprintId = fingerprintId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFingerprintHash() {
        return fingerprintHash;
    }

    public void setFingerprintHash(String fingerprintHash) {
        this.fingerprintHash = fingerprintHash;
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
