package com.biosign.dto;

public class SignatureStyleDTO {

    private String styleId;
    private String imagePath;

    public SignatureStyleDTO() {}

    public SignatureStyleDTO(String styleId, String imagePath) {
        this.styleId = styleId;
        this.imagePath = imagePath;
    }

    public String getStyleId() {
        return styleId;
    }

    public void setStyleId(String styleId) {
        this.styleId = styleId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}