
package com.rentora.model;

import java.sql.Timestamp;

public class EquipmentAvailability {

    private int availabilityId;
    private int equipmentId;

    private Timestamp startDatetime;
    private Timestamp endDatetime;

    private String availabilityStatus;
    private String reason;
    private Timestamp createdAt;

    public EquipmentAvailability() {
    }

    public EquipmentAvailability(int availabilityId, int equipmentId,
            Timestamp startDatetime,
            Timestamp endDatetime,
            String availabilityStatus,
            String reason,
            Timestamp createdAt) {

        this.availabilityId = availabilityId;
        this.equipmentId = equipmentId;
        this.startDatetime = startDatetime;
        this.endDatetime = endDatetime;
        this.availabilityStatus = availabilityStatus;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    public int getAvailabilityId() {
        return availabilityId;
    }

    public void setAvailabilityId(int availabilityId) {
        this.availabilityId = availabilityId;
    }

    public int getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(int equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Timestamp getStartDatetime() {
        return startDatetime;
    }

    public void setStartDatetime(Timestamp startDatetime) {
        this.startDatetime = startDatetime;
    }

    public Timestamp getEndDatetime() {
        return endDatetime;
    }

    public void setEndDatetime(Timestamp endDatetime) {
        this.endDatetime = endDatetime;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
