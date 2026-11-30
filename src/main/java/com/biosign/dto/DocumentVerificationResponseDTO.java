package com.biosign.dto;

public class DocumentVerificationResponseDTO {

    private Long documentId;

    private String documentName;

    private String status;

    private String message;

    private String documentHash;

    private String signatureId;

    private String userId;

    private String signerName;

    private String signerEmail;

    private String signatureStyle;

    private String signatureHash;

    private String signedTimestamp;

    private String bioSignVersion;

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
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

    public String getDocumentHash() {
        return documentHash;
    }

    public void setDocumentHash(String documentHash) {
        this.documentHash = documentHash;
    }

    public String getSignatureId() {
        return signatureId;
    }

    public void setSignatureId(String signatureId) {
        this.signatureId = signatureId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSignerName() {
        return signerName;
    }

    public void setSignerName(String signerName) {
        this.signerName = signerName;
    }

    public String getSignerEmail() {
        return signerEmail;
    }

    public void setSignerEmail(String signerEmail) {
        this.signerEmail = signerEmail;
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

    public String getSignedTimestamp() {
        return signedTimestamp;
    }

    public void setSignedTimestamp(String signedTimestamp) {
        this.signedTimestamp = signedTimestamp;
    }

    public String getBioSignVersion() {
        return bioSignVersion;
    }

    public void setBioSignVersion(String bioSignVersion) {
        this.bioSignVersion = bioSignVersion;
    }
}