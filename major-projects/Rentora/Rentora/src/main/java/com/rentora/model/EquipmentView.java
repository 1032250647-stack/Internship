package com.rentora.model;

public class EquipmentView {
    private Equipment equipment;
    private String categoryName;
    private String ownerName;
    private String primaryImagePath;
    private double averageRating;
    private int reviewCount;

    public Equipment getEquipment() { return equipment; }
    public void setEquipment(Equipment equipment) { this.equipment = equipment; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getPrimaryImagePath() { return primaryImagePath; }
    public void setPrimaryImagePath(String primaryImagePath) { this.primaryImagePath = primaryImagePath; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
}
