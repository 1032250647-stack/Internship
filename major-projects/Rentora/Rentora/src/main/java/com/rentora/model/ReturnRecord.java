
package com.rentora.model;

import java.sql.Timestamp;

public class ReturnRecord {

    private int returnId;
    private int bookingId;

    private String conditionAtPickup;
    private String conditionAtReturn;

    private String pickupNotes;
    private String returnNotes;

    private String pickupPhotos;
    private String returnPhotos;

    private boolean damageReported;

    private Timestamp returnedAt;
    private String inspectionStatus;
    private Timestamp createdAt;

    public ReturnRecord() {
    }

    public ReturnRecord(int returnId, int bookingId,
            String conditionAtPickup,
            String conditionAtReturn,
            String pickupNotes, String returnNotes,
            String pickupPhotos, String returnPhotos,
            boolean damageReported,
            Timestamp returnedAt,
            String inspectionStatus,
            Timestamp createdAt) {

        this.returnId = returnId;
        this.bookingId = bookingId;
        this.conditionAtPickup = conditionAtPickup;
        this.conditionAtReturn = conditionAtReturn;
        this.pickupNotes = pickupNotes;
        this.returnNotes = returnNotes;
        this.pickupPhotos = pickupPhotos;
        this.returnPhotos = returnPhotos;
        this.damageReported = damageReported;
        this.returnedAt = returnedAt;
        this.inspectionStatus = inspectionStatus;
        this.createdAt = createdAt;
    }

    public int getReturnId() {
        return returnId;
    }

    public void setReturnId(int returnId) {
        this.returnId = returnId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public String getConditionAtPickup() {
        return conditionAtPickup;
    }

    public void setConditionAtPickup(String conditionAtPickup) {
        this.conditionAtPickup = conditionAtPickup;
    }

    public String getConditionAtReturn() {
        return conditionAtReturn;
    }

    public void setConditionAtReturn(String conditionAtReturn) {
        this.conditionAtReturn = conditionAtReturn;
    }

    public String getPickupNotes() {
        return pickupNotes;
    }

    public void setPickupNotes(String pickupNotes) {
        this.pickupNotes = pickupNotes;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
    }

    public String getPickupPhotos() {
        return pickupPhotos;
    }

    public void setPickupPhotos(String pickupPhotos) {
        this.pickupPhotos = pickupPhotos;
    }

    public String getReturnPhotos() {
        return returnPhotos;
    }

    public void setReturnPhotos(String returnPhotos) {
        this.returnPhotos = returnPhotos;
    }

    public boolean isDamageReported() {
        return damageReported;
    }

    public void setDamageReported(boolean damageReported) {
        this.damageReported = damageReported;
    }

    public Timestamp getReturnedAt() {
        return returnedAt;
    }

    public void setReturnedAt(Timestamp returnedAt) {
        this.returnedAt = returnedAt;
    }

    public String getInspectionStatus() {
        return inspectionStatus;
    }

    public void setInspectionStatus(String inspectionStatus) {
        this.inspectionStatus = inspectionStatus;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
