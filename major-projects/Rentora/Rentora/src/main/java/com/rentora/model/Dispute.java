
package com.rentora.model;

import java.sql.Timestamp;

public class Dispute {

    private int disputeId;
    private int bookingId;
    private int reportedBy;

    private String disputeType;
    private String description;
    private String evidencePhotos;
    private String disputeStatus;
    private String adminRemarks;

    private Timestamp resolutionDate;
    private Timestamp createdAt;

    public Dispute() {
    }

    public Dispute(int disputeId, int bookingId, int reportedBy,
            String disputeType, String description,
            String evidencePhotos, String disputeStatus,
            String adminRemarks, Timestamp resolutionDate,
            Timestamp createdAt) {

        this.disputeId = disputeId;
        this.bookingId = bookingId;
        this.reportedBy = reportedBy;
        this.disputeType = disputeType;
        this.description = description;
        this.evidencePhotos = evidencePhotos;
        this.disputeStatus = disputeStatus;
        this.adminRemarks = adminRemarks;
        this.resolutionDate = resolutionDate;
        this.createdAt = createdAt;
    }

    public int getDisputeId() {
        return disputeId;
    }

    public void setDisputeId(int disputeId) {
        this.disputeId = disputeId;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public int getReportedBy() {
        return reportedBy;
    }

    public void setReportedBy(int reportedBy) {
        this.reportedBy = reportedBy;
    }

    public String getDisputeType() {
        return disputeType;
    }

    public void setDisputeType(String disputeType) {
        this.disputeType = disputeType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEvidencePhotos() {
        return evidencePhotos;
    }

    public void setEvidencePhotos(String evidencePhotos) {
        this.evidencePhotos = evidencePhotos;
    }

    public String getDisputeStatus() {
        return disputeStatus;
    }

    public void setDisputeStatus(String disputeStatus) {
        this.disputeStatus = disputeStatus;
    }

    public String getAdminRemarks() {
        return adminRemarks;
    }

    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }

    public Timestamp getResolutionDate() {
        return resolutionDate;
    }

    public void setResolutionDate(Timestamp resolutionDate) {
        this.resolutionDate = resolutionDate;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
