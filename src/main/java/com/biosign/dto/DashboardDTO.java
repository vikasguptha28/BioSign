package com.biosign.dto;

import java.util.List;

import com.biosign.entity.Document;

public class DashboardDTO {

    private String fullName;
    private String email;
    private String phone;
    private String memberSince;

    private int totalDocuments;
    private int verifiedDocuments;
    private int pendingDocuments;

    private String signatureVersion;
    private String signatureImagePath;

    private List<Document> recentDocuments;

    public DashboardDTO() {
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMemberSince() {
        return memberSince;
    }

    public void setMemberSince(String memberSince) {
        this.memberSince = memberSince;
    }

    public int getTotalDocuments() {
        return totalDocuments;
    }

    public void setTotalDocuments(int totalDocuments) {
        this.totalDocuments = totalDocuments;
    }

    public int getVerifiedDocuments() {
        return verifiedDocuments;
    }

    public void setVerifiedDocuments(int verifiedDocuments) {
        this.verifiedDocuments = verifiedDocuments;
    }

    public int getPendingDocuments() {
        return pendingDocuments;
    }

    public void setPendingDocuments(int pendingDocuments) {
        this.pendingDocuments = pendingDocuments;
    }

    public String getSignatureVersion() {
        return signatureVersion;
    }

    public void setSignatureVersion(String signatureVersion) {
        this.signatureVersion = signatureVersion;
    }

    public String getSignatureImagePath() {
        return signatureImagePath;
    }

    public void setSignatureImagePath(String signatureImagePath) {
        this.signatureImagePath = signatureImagePath;
    }

    public List<Document> getRecentDocuments() {
        return recentDocuments;
    }

    public void setRecentDocuments(List<Document> recentDocuments) {
        this.recentDocuments = recentDocuments;
    }
}