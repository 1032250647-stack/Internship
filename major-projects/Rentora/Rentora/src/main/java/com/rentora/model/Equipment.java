
package com.rentora.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Equipment {

    private int equipmentId;
    private int ownerId;
    private int categoryId;

    private String equipmentName;
    private String description;
    private String brand;
    private String model;

    private String conditionStatus;
    private BigDecimal rentalPrice;
    private String priceUnit;
    private BigDecimal securityDeposit;

    private String availabilityStatus;
    private String approvalStatus;

    private Timestamp createdAt;

    // Default constructor
    public Equipment() {
    }

    // Parameterized constructor
    public Equipment(int equipmentId, int ownerId, int categoryId,
            String equipmentName, String description,
            String brand, String model, String conditionStatus,
            BigDecimal rentalPrice, String priceUnit,
            BigDecimal securityDeposit, String availabilityStatus,
            String approvalStatus, Timestamp createdAt) {

        this.equipmentId = equipmentId;
        this.ownerId = ownerId;
        this.categoryId = categoryId;
        this.equipmentName = equipmentName;
        this.description = description;
        this.brand = brand;
        this.model = model;
        this.conditionStatus = conditionStatus;
        this.rentalPrice = rentalPrice;
        this.priceUnit = priceUnit;
        this.securityDeposit = securityDeposit;
        this.availabilityStatus = availabilityStatus;
        this.approvalStatus = approvalStatus;
        this.createdAt = createdAt;
    }

    // Getters and Setters

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public int getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public void setEquipmentName(String equipmentName) {
        this.equipmentName = equipmentName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getConditionStatus() {
        return conditionStatus;
    }

    public void setConditionStatus(String conditionStatus) {
        this.conditionStatus = conditionStatus;
    }

    public BigDecimal getRentalPrice() {
        return rentalPrice;
    }

    public void setRentalPrice(BigDecimal rentalPrice) {
        this.rentalPrice = rentalPrice;
    }

    public String getPriceUnit() {
        return priceUnit;
    }

    public void setPriceUnit(String priceUnit) {
        this.priceUnit = priceUnit;
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(BigDecimal securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
