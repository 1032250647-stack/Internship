
package com.rentora.model;

import java.sql.Timestamp;

public class EquipmentImage {

    private int imageId;
    private int equipmentId;
    private String imagePath;
    private boolean primary;
    private Timestamp uploadedAt;

    public EquipmentImage() {
    }

    public EquipmentImage(int imageId, int equipmentId,
            String imagePath, boolean primary,
            Timestamp uploadedAt) {

        this.imageId = imageId;
        this.equipmentId = equipmentId;
        this.imagePath = imagePath;
        this.primary = primary;
        this.uploadedAt = uploadedAt;
    }

    public int getImageId() {
        return imageId;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public boolean isPrimary() {
        return primary;
    }

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }

    public Timestamp getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(Timestamp uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
